#!/usr/bin/env python3
"""
Main CLI entry point for the Spring Boot → MuleSoft POC converter.

Usage:
    python convert.py <zip|git> [--component <source-file-path>]

Examples:
    python convert.py https://github.com/example/spring-boot-demo.git
    python convert.py ./my-spring-app.zip --component src/main/java/com/example/DemoController.java
"""
import argparse
import hashlib
import json
import logging
import os
import shutil
import subprocess
import sys
import tempfile
import time
from pathlib import Path

from inventory import generate_inventory
from ai_client import AIClient
import yaml

# --------------------------------------------------------------------------- #
# Logging configuration
# --------------------------------------------------------------------------- #
log_dir = Path(__file__).resolve().parent / "logs"
log_dir.mkdir(exist_ok=True)
log_file = log_dir / f"run-{time.strftime('%Y%m%dT%H%M%S')}.log"

logger = logging.getLogger("converter")
logger.setLevel(logging.DEBUG)
handler = logging.FileHandler(log_file, encoding="utf-8")
formatter = logging.Formatter(
    '{"timestamp":"%(asctime)s","level":"%(levelname)s","msg":%(message)s}'
)
handler.setFormatter(formatter)
logger.addHandler(handler)

# --------------------------------------------------------------------------- #
# Helper functions
# --------------------------------------------------------------------------- #
def run_subprocess(cmd, cwd=None):
    """Run a command and return (returncode, stdout, stderr)."""
    logger.debug(json.dumps({"action": "run_subprocess", "cmd": cmd, "cwd": str(cwd)}))
    result = subprocess.run(
        cmd,
        cwd=cwd,
        capture_output=True,
        text=True,
        env=os.environ,
    )
    return result.returncode, result.stdout, result.stderr


def extract_zip(zip_path: Path, dest: Path):
    import zipfile

    with zipfile.ZipFile(zip_path, "r") as zf:
        zf.extractall(dest)


def clone_git(repo_url: str, dest: Path):
    rc, out, err = run_subprocess(["git", "clone", "--depth", "1", repo_url, str(dest)])
    if rc != 0:
        raise RuntimeError(f"Git clone failed: {err}")


def validate_project(project_path: Path):
    """Run `mvn -B test` to ensure the Spring Boot project compiles."""
    rc, out, err = run_subprocess(["mvn", "-B", "test"], cwd=project_path)
    if rc != 0:
        raise RuntimeError(f"Project validation failed:\n{out}\n{err}")
    logger.info(json.dumps({"action": "validate_project", "status": "success"}))


def scrub_secrets(project_path: Path):
    """Replace secret values in any application*.yml files with {{SECRET}}."""
    secret_keywords = ["password", "secret", "token", "key"]
    for yml_file in project_path.rglob("application*.yml"):
        with open(yml_file, "r", encoding="utf-8") as f:
            data = yaml.safe_load(f) or {}
        changed = False

        def recurse(d):
            nonlocal changed
            if isinstance(d, dict):
                for k, v in d.items():
                    if any(sk in k.lower() for sk in secret_keywords):
                        d[k] = "{{SECRET}}"
                        changed = True
                    else:
                        recurse(v)
            elif isinstance(d, list):
                for item in d:
                    recurse(item)

        recurse(data)
        if changed:
            with open(yml_file, "w", encoding="utf-8") as f:
                yaml.safe_dump(data, f)
            logger.info(
                json.dumps(
                    {"action": "scrub_secrets", "file": str(yml_file), "status": "scrubbed"}
                )
            )


def render_template(template_path: Path, dest_path: Path, context: dict):
    from jinja2 import Environment, FileSystemLoader

    env = Environment(loader=FileSystemLoader(str(template_path.parent)), autoescape=False)
    template = env.get_template(template_path.name)
    rendered = template.render(**context)
    dest_path.parent.mkdir(parents=True, exist_ok=True)
    with open(dest_path, "w", encoding="utf-8") as f:
        f.write(rendered)


def build_mule_project(mule_proj_path: Path):
    """Run `mvn -B clean verify` inside the generated Mule project."""
    rc, out, err = run_subprocess(["mvn", "-B", "clean", "verify"], cwd=mule_proj_path)
    return rc, out, err


def generate_api_spec(inventory: dict, dest_path: Path):
    """Very simple OpenAPI generation from controller inventory."""
    openapi = {
        "openapi": "3.0.1",
        "info": {"title": "Converted API", "version": "1.0.0"},
        "paths": {},
    }
    for ctrl in inventory.get("controllers", []):
        base = ctrl.get("basePath", "")
        for ep in ctrl.get("endpoints", []):
            path = base + ep["path"]
            method = ep["method"].lower()
            openapi["paths"].setdefault(path, {})[method] = {
                "responses": {"200": {"description": "Success"}}
            }
    with open(dest_path, "w", encoding="utf-8") as f:
        yaml.safe_dump(openapi, f)
    logger.info(
        json.dumps(
            {"action": "generate_api_spec", "file": str(dest_path), "status": "written"}
        )
    )


def main():
    parser = argparse.ArgumentParser(description="Spring Boot → MuleSoft POC converter")
    parser.add_argument(
        "source",
        help="Path to a zip file or a Git HTTPS URL containing a Spring Boot Maven project",
    )
    parser.add_argument(
        "--component",
        help="Limit conversion to a single source file (relative to project root)",
    )
    args = parser.parse_args()

    # ------------------------------------------------------------------- #
    # 1. Acquire source project
    # ------------------------------------------------------------------- #
    work_dir = Path(tempfile.mkdtemp(prefix="spring2mule_"))
    logger.info(json.dumps({"action": "setup", "work_dir": str(work_dir)}))

    source_path = Path(args.source)
    if source_path.is_file() and source_path.suffix == ".zip":
        extract_zip(source_path, work_dir)
        project_root = next(work_dir.iterdir())
    else:
        # Assume git URL
        clone_git(args.source, work_dir)
        project_root = work_dir

    logger.info(
        json.dumps({"action": "acquire_source", "project_root": str(project_root)})
    )

    # ------------------------------------------------------------------- #
    # 2. Validate compilation
    # ------------------------------------------------------------------- #
    try:
        validate_project(project_root)
    except Exception as e:
        logger.error(json.dumps({"action": "validate_project", "error": str(e)}))
        sys.exit(1)

    # ------------------------------------------------------------------- #
    # 3. Secret scrubbing
    # ------------------------------------------------------------------- #
    scrub_secrets(project_root)

    # ------------------------------------------------------------------- #
    # 4. Inventory generation
    # ------------------------------------------------------------------- #
    inventory = generate_inventory(project_root)
    output_root = Path(__file__).resolve().parent / "output"
    output_root.mkdir(exist_ok=True)
    inventory_path = output_root / "inventory-report.json"
    with open(inventory_path, "w", encoding="utf-8") as f:
        json.dump(inventory, f, indent=2)
    logger.info(
        json.dumps({"action": "inventory", "file": str(inventory_path), "status": "saved"})
    )

    # ------------------------------------------------------------------- #
    # 5. Prepare Mule project skeleton
    # ------------------------------------------------------------------- #
    mule_proj = output_root / "mule-project"
    (mule_proj / "src/main/mule").mkdir(parents=True, exist_ok=True)
    (mule_proj / "src/main/resources").mkdir(parents=True, exist_ok=True)
    (mule_proj / "src/test/munit").mkdir(parents=True, exist_ok=True)

    # Render pom.xml and mule-artifact.json
    tmpl_dir = Path(__file__).resolve().parent / "templates"
    render_template(
        tmpl_dir / "pom.xml.j2",
        mule_proj / "pom.xml",
        {"project_name": "converted-mule-app"},
    )
    render_template(
        tmpl_dir / "mule-artifact.json.j2",
        mule_proj / "mule-artifact.json",
        {"groupId": "com.example", "artifactId": "converted-mule-app"},
    )

    # ------------------------------------------------------------------- #
    # 6. API spec generation
    # ------------------------------------------------------------------- #
    api_spec_path = mule_proj / "src/main/mule" / "api-spec.yaml"
    generate_api_spec(inventory, api_spec_path)

    # ------------------------------------------------------------------- #
    # 7. AI‑driven conversion
    # ------------------------------------------------------------------- #
    ai = AIClient()
    mapping_guide_path = tmpl_dir / "mapping_guide.txt"
    with open(mapping_guide_path, "r", encoding="utf-8") as f:
        mapping_guide = f.read()

    conversion_report = {}
    source_files = []
    if args.component:
        source_files = [project_root / args.component]
    else:
        source_files = list(project_root.rglob("src/main/java/**/*.java"))

    for src_file in source_files:
        rel_path = src_file.relative_to(project_root)
        with open(src_file, "r", encoding="utf-8") as f:
            content = f.read()

        prompt = (
            "You are converting a Spring Boot Java file to Mule 4 XML/DataWeave.\n"
            "Mapping guide:\n"
            f"{mapping_guide}\n"
            "Source file content:\n"
            f"{content}\n"
            "Provide only the Mule XML/DataWeave content."
        )

        # Call both providers
        responses = ai.call_models(prompt)

        # Choose the first successful response (simple heuristic)
        mule_content = None
        model_used = None
        for model_name, resp in responses.items():
            if resp and resp.get("content"):
                mule_content = resp["content"]
                model_used = model_name
                break

        # Determine destination path
        dest_rel = Path("src/main/mule") / rel_path.with_suffix(".xml")
        dest_path = mule_proj / dest_rel
        dest_path.parent.mkdir(parents=True, exist_ok=True)
        if mule_content:
            with open(dest_path, "w", encoding="utf-8") as f:
                f.write(mule_content)
            confidence = "high"
        else:
            # Write placeholder with TODO
            with open(dest_path, "w", encoding="utf-8") as f:
                f.write("<!-- TODO: conversion failed -->")
            confidence = "low"

        conversion_report[str(rel_path)] = {
            "generated_path": str(dest_rel),
            "confidence": confidence,
            "model_used": model_used,
            "retry_attempts": 0,
            "unmapped_constructs": [] if confidence == "high" else ["unknown"],
        }

    # ------------------------------------------------------------------- #
    # 8. Build & self‑check loop (simple implementation)
    # ------------------------------------------------------------------- #
    max_attempts = 3
    for attempt in range(1, max_attempts + 1):
        rc, out, err = build_mule_project(mule_proj)
        if rc == 0:
            logger.info(
                json.dumps(
                    {"action": "build", "attempt": attempt, "status": "success"}
                )
            )
            break
        else:
            logger.warning(
                json.dumps(
                    {
                        "action": "build",
                        "attempt": attempt,
                        "status": "failure",
                        "error": err[:200],
                    }
                )
            )
            # Simple retry: re‑invoke AI with previous error appended
            for src_file in source_files:
                rel_path = src_file.relative_to(project_root)
                entry = conversion_report[str(rel_path)]
                if entry["confidence"] == "low":
                    continue  # already low confidence
                with open(src_file, "r", encoding="utf-8") as f:
                    content = f.read()
                retry_prompt = (
                    f"{prompt}\n\nPrevious build error:\n{err}\nPlease adjust the Mule XML."
                )
                resp = ai.call_models(retry_prompt)
                # Overwrite the generated file with new content (if any)
                for model_name, r in resp.items():
                    if r and r.get("content"):
                        dest_rel = Path("src/main/mule") / rel_path.with_suffix(".xml")
                        dest_path = mule_proj / dest_rel
                        with open(dest_path, "w", encoding="utf-8") as f:
                            f.write(r["content"])
                        entry["confidence"] = "medium"
                        entry["retry_attempts"] = attempt
                        break
            # continue loop; after max_attempts we will leave low‑confidence TODOs

    # ------------------------------------------------------------------- #
    # 9. Write conversion report
    # ------------------------------------------------------------------- #
    conv_report_path = output_root / "conversion-report.json"
    with open(conv_report_path, "w", encoding="utf-8") as f:
        json.dump(conversion_report, f, indent=2)

    logger.info(
        json.dumps(
            {
                "action": "final_report",
                "conversion_report": str(conv_report_path),
                "run_log": str(log_file),
            }
        )
    )
    print(f"Conversion completed. See {output_root} for results.")


if __name__ == "__main__":
    main()

import hashlib
import json
import logging
import os
from typing import Dict

import openai
import anthropic

logger = logging.getLogger("converter")

# Pricing (USD per 1k tokens)
PRICING = {
    "openai": 0.005,
    "anthropic": 0.003,
}


class AIClient:
    """
    Wrapper for OpenAI and Anthropic LLM calls.
    Handles prompt hashing, token usage estimation and cost calculation.
    """

    def __init__(self):
        openai.api_key = os.getenv("OPENAI_API_KEY")
        self.anthropic_client = anthropic.Anthropic(api_key=os.getenv("ANTHROPIC_API_KEY"))

    @staticmethod
    def _hash_prompt(prompt: str) -> str:
        return hashlib.sha256(prompt.encode("utf-8")).hexdigest()

    def _log_usage(self, provider: str, model: str, prompt_hash: str, tokens: int):
        cost = (tokens / 1000) * PRICING[provider]
        logger.info(
            json.dumps(
                {
                    "provider": provider,
                    "model": model,
                    "prompt_hash": prompt_hash,
                    "tokens": tokens,
                    "estimated_cost_usd": round(cost, 6),
                }
            )
        )

    def call_models(self, prompt: str) -> Dict[str, Dict]:
        """
        Calls both OpenAI (gpt-4o) and Anthropic (claude-3-sonnet) with the same prompt.
        Returns a dict:
            {
                "openai": {"model": "...", "content": "...", "tokens": N},
                "anthropic": {"model": "...", "content": "...", "tokens": N}
            }
        """
        results = {}
        prompt_hash = self._hash_prompt(prompt)

        # OpenAI
        try:
            response = openai.ChatCompletion.create(
                model="gpt-4o",
                messages=[{"role": "user", "content": prompt}],
                temperature=0,
            )
            content = response.choices[0].message.content.strip()
            usage = response.usage
            tokens = usage.total_tokens if usage else 0
            self._log_usage("openai", "gpt-4o", prompt_hash, tokens)
            results["openai"] = {"model": "gpt-4o", "content": content, "tokens": tokens}
        except Exception as e:
            logger.error(
                json.dumps(
                    {"provider": "openai", "error": str(e), "prompt_hash": prompt_hash}
                )
            )
            results["openai"] = {"model": "gpt-4o", "content": None, "tokens": 0}

        # Anthropic
        try:
            response = self.anthropic_client.messages.create(
                model="claude-3-sonnet-20240229",
                max_tokens=4000,
                temperature=0,
                messages=[{"role": "user", "content": prompt}],
            )
            content = response.content[0].text.strip()
            # Anthropic does not expose token usage in the free SDK; estimate via length
            tokens = len(prompt.split()) + len(content.split())
            self._log_usage("anthropic", "claude-3-sonnet", prompt_hash, tokens)
            results["anthropic"] = {
                "model": "claude-3-sonnet-

package com.example.xmlpayload.model;

import jakarta.xml.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Root payload representing an Order.
 */
@XmlRootElement(name = "Order")
@XmlAccessorType(XmlAccessType

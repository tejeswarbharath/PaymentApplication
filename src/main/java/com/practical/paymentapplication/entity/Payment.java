package com.practical.paymentapplication.entity;

import java.util.List;

public record Payment(long payment_id, String payment_method, List<Customer> customer_info) {
}

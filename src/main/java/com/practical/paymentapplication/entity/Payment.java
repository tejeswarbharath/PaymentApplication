package com.practical.paymentapplication.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "payment")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long payment_id;

    private String payment_method;

    @ManyToMany
    private List<Customer> customer_info = new ArrayList<>();

    public Payment() {
    }

    public Payment(long payment_id, String payment_method, List<Customer> customer_info) {
        this.payment_id = payment_id;
        this.payment_method = payment_method;
        this.customer_info = customer_info != null ? customer_info : new ArrayList<>();
    }

    public long getPayment_id() {
        return payment_id;
    }

    public void setPayment_id(long payment_id) {
        this.payment_id = payment_id;
    }

    public String getPayment_method() {
        return payment_method;
    }

    public void setPayment_method(String payment_method) {
        this.payment_method = payment_method;
    }

    public List<Customer> getCustomer_info() {
        return customer_info;
    }

    public void setCustomer_info(List<Customer> customer_info) {
        this.customer_info = customer_info;
    }
}
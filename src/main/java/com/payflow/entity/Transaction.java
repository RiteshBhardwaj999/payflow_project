package com.payflow.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "TRANSACTION")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Sender UPI ID is required")
    @Pattern(regexp = "^[A-Za-z0-9._-]+@[A-Za-z0-9.-]+$", message = "Sender UPI ID must be in a valid format")
    @Column(name = "sender_upi_id", nullable = false)
    private String senderUpiId;

    @NotBlank(message = "Receiver UPI ID is required")
    @Pattern(regexp = "^[A-Za-z0-9._-]+@[A-Za-z0-9.-]+$", message = "Receiver UPI ID must be in a valid format")
    @Column(name = "receiver_upi_id", nullable = false)
    private String receiverUpiId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", inclusive = true, message = "Amount must be greater than zero")
    private Double amount;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSenderUpiId() { return senderUpiId; }
    public void setSenderUpiId(String senderUpiId) { this.senderUpiId = senderUpiId; }

    public String getReceiverUpiId() { return receiverUpiId; }
    public void setReceiverUpiId(String receiverUpiId) { this.receiverUpiId = receiverUpiId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
}

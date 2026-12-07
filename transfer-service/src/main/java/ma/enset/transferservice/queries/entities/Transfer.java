package ma.enset.transferservice.queries.entities;

import jakarta.persistence.*;
import ma.enset.common.enums.TransferType;
import ma.enset.common.enums.TransferStatus;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transfers")
public class Transfer {

    @Id
    private String id;

    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal amount;
    private String description;

    @Column(name = "transfer_date")
    private Instant date;

    @Enumerated(EnumType.STRING)
    private TransferType type;

    @Enumerated(EnumType.STRING)
    private TransferStatus status;

    public Transfer() {}

    public Transfer(String id, String beneficiaryId,
                    String sourceRib, BigDecimal amount,
                    String description, Instant date,
                    TransferType type, TransferStatus status) {

        this.id = id;
        this.beneficiaryId = beneficiaryId;
        this.sourceRib = sourceRib;
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.type = type;
        this.status = status;
    }

    public String getId() { return id; }

    public String getBeneficiaryId() { return beneficiaryId; }

    public String getSourceRib() { return sourceRib; }

    public BigDecimal getAmount() { return amount; }

    public String getDescription() { return description; }

    public Instant getDate() { return date; }

    public TransferType getType() { return type; }

    public TransferStatus getStatus() { return status; }

    public void setStatus(TransferStatus status) {
        this.status = status;
    }
}

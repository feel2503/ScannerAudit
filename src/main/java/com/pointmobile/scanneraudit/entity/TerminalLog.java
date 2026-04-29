package com.pointmobile.scanneraudit.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static jakarta.persistence.GenerationType.IDENTITY;

@EqualsAndHashCode(callSuper = false)
@Getter
@Entity
@Data
@AllArgsConstructor
@Builder
public class TerminalLog extends BaseEntity {
    public TerminalLog() {
    }

    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "terminal_log_id")
    private  Long id;

    String terminalSn;
    String model;

    @Schema(description = "Scan Count[Success/Fail(Total)] : 1/0(1)")
    private String scanCount;

    @Schema(description = "1743(ms)")
    private Integer scanTime;

    @Schema(description = "00-00:00:00")
    private String elapsedTime;

    @Schema(description = "-208mA")
    private Integer mainBattMa;

    @Schema(description = "30%(25)")
    private Integer mainBattPer;

    @Schema(description = "3702mV")
    private Integer mainBattMv;

    @Schema(description = "100%")
    private Integer backupBattPer;

    @Schema(description = "4145mV")
    private Integer backupBattMv;

    @Schema(description = "35.1C")
    private BigDecimal terminalTemp;

    @Schema(description = "Battery Mode")
    private String chargingFlag;

    @Schema(description = "Pointmobile")
    private String barcodeData;

    @Schema(description = "Test ID")
    private String testId;

    @Schema(description = "Result String")
    private String strResult;

    @Schema(description = "4145mV")
    private Integer failCount;
}

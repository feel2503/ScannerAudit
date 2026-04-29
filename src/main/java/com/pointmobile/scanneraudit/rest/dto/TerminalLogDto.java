package com.pointmobile.scanneraudit.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "계정 모델")
public class TerminalLogDto {
    @Schema(description = "Test ID")
    private String testId;

    @Schema(description = "S/N")
    String terminalSn;
    @Schema(description = "Model Name")
    String model;

    String strResult;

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

    @Schema(description = "1")
    private Integer failCount;
}

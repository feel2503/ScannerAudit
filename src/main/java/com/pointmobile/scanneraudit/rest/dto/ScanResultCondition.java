package com.pointmobile.scanneraudit.rest.dto;



import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Optional;

@Data
@Schema(description = "페이징")
public class ScanResultCondition {
    @Schema(description = "App Name", example = "")
    Optional<String>  model;
    @Schema(description = "App Id", example = "1")
    Optional<String>  terminalSn;

    @Schema(description = "page", example = "1")
    Integer page=1;
    @Schema(description = "limit", example = "10")
    Integer limit=10;

    String sortColumn ="id";
    String sortDirect ="DESC";
}

package com.pointmobile.scanneraudit.rest;

import com.pointmobile.scanneraudit.entity.TerminalLog;
import com.pointmobile.scanneraudit.entity.repository.CustomRepository;
import com.pointmobile.scanneraudit.entity.repository.TerminalLogRepository;
import com.pointmobile.scanneraudit.rest.dto.ScanResultCondition;
import com.pointmobile.scanneraudit.rest.dto.TerminalLogDto;
import com.pointmobile.scanneraudit.rest.service.RestService;
import com.pointmobile.scanneraudit.system.common.ApiResultResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;


@RestController
public class RestApiController extends BaseController {
    private Logger logger = LoggerFactory.getLogger(RestApiController.class);

    @Autowired
    RestService restService;
    @Autowired
    TerminalLogRepository terminalLogRepository;
    @Autowired
    CustomRepository customRepository;

    @Operation(summary = "(호출:모바일App/Web)신규 디바이스 등록/수정")
    @CrossOrigin(origins = "*", allowedHeaders = "*")
    @PostMapping(value = "/scan-result", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResultResponse> saveScanLon(@RequestBody TerminalLogDto terminalLogDto) throws Exception {
        if(terminalLogDto == null){
            return new ResponseEntity<ApiResultResponse>(
                    ApiResultResponse.builder()
                            .message("data is null")
                            .build(),
                    HttpStatus.OK
            );
        }

//        TerminalLog terminalLog = TerminalLog.builder()
//                .testId(terminalLogDto.getTestId()+"_"+terminalLogDto.getTerminalSn())
//                .terminalSn(terminalLogDto.getTerminalSn())
//                .model(terminalLogDto.getModel())
//                .scanCount(terminalLogDto.getScanCount())
//                .scanTime(terminalLogDto.getScanTime())
//                .elapsedTime(terminalLogDto.getElapsedTime())
//                .mainBattMa(terminalLogDto.getMainBattMa())
//                .mainBattPer(terminalLogDto.getMainBattPer())
//                .mainBattMv(terminalLogDto.getMainBattMv())
//                .backupBattPer(terminalLogDto.getBackupBattPer())
//                .backupBattMv(terminalLogDto.getBackupBattMv())
//                .terminalTemp(terminalLogDto.getTerminalTemp())
//                .chargingFlag(terminalLogDto.getChargingFlag())
//                .barcodeData(terminalLogDto.getBarcodeData())
//                .strResult(terminalLogDto.getStrResult())
//                .build();

        restService.saveScanResult(terminalLogDto);

        return new ResponseEntity<ApiResultResponse>(
                ApiResultResponse.builder()
                        .message("success")
                        .build(),
                HttpStatus.OK
        );
    }

    @Operation(summary = "(호출:모바일App/Web)신규 디바이스 등록/수정")
    @CrossOrigin(origins = "*", allowedHeaders = "*")
    @PostMapping(value = "/get-scan-result", produces = MediaType.APPLICATION_JSON_VALUE)
    public PageImpl<TerminalLog> getScanLog(@RequestBody ScanResultCondition scanResultCondition) throws Exception {
        Sort.Direction direction = Sort.Direction.ASC;
        if (scanResultCondition.getSortDirect().equals("DESC")) {
            direction = Sort.Direction.DESC;
        }
        Sort.Order order = new Sort.Order(direction, scanResultCondition.getSortColumn());
        Sort orderBy = Sort.by(order);

        Pageable paging = PageRequest.of(scanResultCondition.getPage() - 1, scanResultCondition.getLimit(), orderBy);
        Page<TerminalLog> terminalLogs = customRepository.getScanResultList(paging, scanResultCondition);
        PageImpl<TerminalLog> pageImpl = new PageImpl<TerminalLog>(terminalLogs.getContent(), terminalLogs.getPageable(), terminalLogs.getTotalElements());
        return pageImpl;
    }

}

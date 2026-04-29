package com.pointmobile.scanneraudit.rest.service;

import com.pointmobile.scanneraudit.entity.TerminalLog;
import com.pointmobile.scanneraudit.entity.repository.TerminalLogRepository;
import com.pointmobile.scanneraudit.rest.dto.TerminalLogDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class RestService {
    private Logger logger = LoggerFactory.getLogger(RestService.class);

    @Autowired
    TerminalLogRepository terminalLogRepository;

    public void saveScanResult(TerminalLogDto terminalLogDto) {
        String[] parts = terminalLogDto.getStrResult().split(",");

        TerminalLog terminalLog = TerminalLog.builder()
                .testId(terminalLogDto.getTestId() + "_" + terminalLogDto.getTerminalSn())
                .terminalSn(terminalLogDto.getTerminalSn())
                .model(terminalLogDto.getModel())
                .scanCount(parts[0])
                .scanTime(getIntValue(parts[1]))
                .elapsedTime(parts[2])
                .mainBattMa(getIntValue(parts[3]))
                .mainBattPer(getPerValue(parts[4]))
                .mainBattMv(getIntValue(parts[5]))
                .backupBattPer(getIntValue(parts[6]))
                .backupBattMv(getIntValue(parts[7]))
                .terminalTemp(getBigdecimalValue(parts[8]))
                .chargingFlag(parts[9])
                .barcodeData(parts[10])
                .strResult(terminalLogDto.getStrResult())
                .failCount(getFaileCount(parts[0]))
                .build();


        terminalLogRepository.save(terminalLog);
    }

    private int getIntValue(String input) {
        try {
            String numericPart = input.replaceAll("[^-0-9]", "");
            int result = Integer.parseInt(numericPart);
            return result;
        } catch (Exception e) {
            return 0;
        }
    }

    private int getPerValue(String input) {
        try {
            String firstPart = input.split("%")[0];
            int result = Integer.parseInt(firstPart.trim());
            return result;
        } catch (Exception e) {
            return 0;
        }
    }

    private BigDecimal getBigdecimalValue(String input) {
        try {
            String numericPart = input.replaceAll("[^-0-9]", "");
            BigDecimal result = new BigDecimal(numericPart);
            return result;
        } catch (Exception e) {
            return new BigDecimal("0.0");
        }
    }

    private int getFaileCount(String input) {
        try {
            String afterSlash = input.substring(input.indexOf("/") + 1);
            String targetValue = afterSlash.substring(0, afterSlash.indexOf("("));
            int result = Integer.parseInt(targetValue); // 10
            return result;
        } catch (Exception e) {
            return 0;
        }
    }
}

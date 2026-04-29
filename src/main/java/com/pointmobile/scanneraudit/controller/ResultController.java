package com.pointmobile.scanneraudit.controller;

import com.pointmobile.scanneraudit.entity.TerminalLog;
import com.pointmobile.scanneraudit.entity.repository.CustomRepository;
import com.pointmobile.scanneraudit.entity.repository.TerminalLogRepository;
import com.pointmobile.scanneraudit.rest.dto.TestGroupCountDto;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/")
public class ResultController {
    @Autowired
    TerminalLogRepository terminalLogRepository;
    @Autowired
    CustomRepository customRepository;

//    @GetMapping("/result")
//    public String result(Model model, @PageableDefault(page = 0, size = 50, sort = "id", direction = Sort.Direction.DESC) Pageable pageable){
//
//        Page<TerminalLog> terminalLogs = terminalLogRepository.findAll(pageable);
//
//        int nowPage = terminalLogs.getPageable().getPageNumber() + 1; // 현재 페이지를 가져옴 , 0에서 시작하기에 처리를 위해 + 1
//        int startPage = Math.max(nowPage - 4, 1); // Math.max(a, b) -- a 와 b 중 큰 값을 반환 --> 그냥 nowPAge - 4만 하면 nowpage가 1인 경우 -3도 가능하기에 이를 방지하기 위함
//        int endPage = Math.min(nowPage + 5, terminalLogs.getTotalPages()); // totalPage보다 크면 안되기에 두개 중 최소값 반환하는 Math.min을 사용
//
//
//        PageImpl<TerminalLog> pageImpl = new PageImpl<TerminalLog>(terminalLogs.getContent(), terminalLogs.getPageable(), terminalLogs.getTotalElements());
//
//        model.addAttribute("nowPage", nowPage);
//        model.addAttribute("startPage", startPage);
//        model.addAttribute("endPage", endPage);
//        model.addAttribute("resultData", pageImpl);
//
//        return "result";
//    }

    @GetMapping("/result")
    public String result(Model model,
                         @PageableDefault(page = 0, size = 50, sort = "regDateTime", direction = Sort.Direction.DESC) Pageable pageable,
                         @RequestParam(name = "testId", required = false) String testId) {

        Page<TerminalLog> terminalLogs;

        // testId 유무에 따른 분기 처리
        if (testId != null && !testId.isEmpty()) {
            terminalLogs = terminalLogRepository.findByTestId(testId, pageable);
        } else {
            terminalLogs = terminalLogRepository.findAll(pageable);
        }

        int nowPage = terminalLogs.getPageable().getPageNumber() + 1;
        int startPage = Math.max(nowPage - 4, 1);
        int endPage = Math.min(nowPage + 5, terminalLogs.getTotalPages());

        // 0개일 때 endPage가 0이 되는 것을 방지
        if (endPage == 0) endPage = 1;

        model.addAttribute("nowPage", nowPage);
        model.addAttribute("startPage", startPage);
        model.addAttribute("endPage", endPage);
        model.addAttribute("resultData", terminalLogs); // PageImpl을 굳이 다시 만들 필요 없이 바로 넘겨도 됩니다.
        model.addAttribute("testId", testId); // 페이지네이션 유지를 위해 view에 다시 전달

        return "result";
    }


    @GetMapping("/resCount")
    public String resCount(Model model, @PageableDefault(page = 0, size = 50, sort = "test_id", direction = Sort.Direction.DESC) Pageable pageable){

        // 1. Repository에서 그룹핑된 결과 페이징 조회
        Page<TestGroupCountDto> groupedLogs = terminalLogRepository.countGroupByTestId(pageable);

        // 2. 페이징 계산 로직 (작성하신 내용과 동일)
        int nowPage = groupedLogs.getPageable().getPageNumber() + 1; // 1부터 시작하도록 보정
        int startPage = Math.max(nowPage - 4, 1);
        int endPage = Math.min(nowPage + 5, groupedLogs.getTotalPages());

        // 데이터가 아예 없어서 totalPages가 0일 경우 endPage가 0이 되는 것을 방지
        if (endPage == 0) {
            endPage = 1;
        }

        // 3. Model에 담기
        model.addAttribute("nowPage", nowPage);
        model.addAttribute("startPage", startPage);
        model.addAttribute("endPage", endPage);

        // 화면에서 루프를 돌릴 실질적인 리스트 데이터
        // HTML(Thymeleaf)에서는 resultData.testId, resultData.logCount 형태로 사용합니다.
        model.addAttribute("resultData", groupedLogs.getContent());

        // 전체 페이징 정보가 필요하다면 Page 객체 자체도 넘길 수 있습니다. (선택사항)
        model.addAttribute("pageInfo", groupedLogs);

        return "resultCount";
    }


    @GetMapping("/download/excel")
    public void downloadExcel(@RequestParam("testId") String testId, HttpServletResponse response) throws IOException {
        // 1. 해당 testId의 데이터 가져오기 (전체 혹은 리스트)
        List<TerminalLog> list = terminalLogRepository.findByTestId(testId, Pageable.unpaged()).getContent();

        // 2. 엑셀 워크북 생성
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Scan Results");

        // 헤더 생성
        String[] headers = {"Scanner Info", "Scan Time", "Elapsed Time", "Main Batt(mA)", "Main Batt(%)",
                "Main Batt(mV)", "Backup Batt(%)", "Backup Batt(mV)", "Temp", "Mode", "Barcode/FW"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }

        // 3. 데이터 삽입
        int rowNum = 1;
        for (TerminalLog log : list) {
            Row row = sheet.createRow(rowNum++);
            String strResult = log.getStrResult(); // "[Scanner]6/0(6), 51(ms), ..."

            if (strResult != null) {
                String[] splitData = strResult.split(",");
                for (int i = 0; i < splitData.length; i++) {
                    row.createCell(i).setCellValue(splitData[i].trim());
                }
            }
        }

        // 4. 파일명 설정 및 전송
        String fileName = testId + ".xlsx";
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");

        workbook.write(response.getOutputStream());
        workbook.close();
    }
}

package com.smartexpense.service;

import com.opencsv.CSVWriter;
import com.smartexpense.model.Expense;
import com.smartexpense.model.User;
import com.smartexpense.repository.ExpenseRepository;
import com.smartexpense.repository.UserRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReportService {
    
    @Autowired
    private ExpenseRepository expenseRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Generate Excel report
     */
    public byte[] generateExcelReport(String userEmail, LocalDate startDate, LocalDate endDate) throws Exception {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Expense> expenses = expenseRepository.findByUserIdAndExpenseDateBetween(
                user.getId(), startDate, endDate);
        
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Expenses Report");
        
        // Create header style
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        
        // Create header row
        Row headerRow = sheet.createRow(0);
        String[] headers = {"Date", "Title", "Category", "Amount", "Description", "Merchant", "Is Anomaly"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        // Fill data
        int rowNum = 1;
        double totalAmount = 0.0;
        for (Expense expense : expenses) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(expense.getExpenseDate().toString());
            row.createCell(1).setCellValue(expense.getTitle());
            row.createCell(2).setCellValue(expense.getCategory() != null ? expense.getCategory().getName() : "N/A");
            row.createCell(3).setCellValue(expense.getAmount());
            row.createCell(4).setCellValue(expense.getDescription() != null ? expense.getDescription() : "");
            row.createCell(5).setCellValue(expense.getMerchantName() != null ? expense.getMerchantName() : "");
            row.createCell(6).setCellValue(expense.getIsAnomaly() ? "Yes" : "No");
            totalAmount += expense.getAmount();
        }
        
        // Add total row
        Row totalRow = sheet.createRow(rowNum);
        Cell totalLabelCell = totalRow.createCell(2);
        totalLabelCell.setCellValue("TOTAL:");
        totalLabelCell.setCellStyle(headerStyle);
        Cell totalAmountCell = totalRow.createCell(3);
        totalAmountCell.setCellValue(totalAmount);
        totalAmountCell.setCellStyle(headerStyle);
        
        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
        
        // Write to byte array
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        
        return outputStream.toByteArray();
    }
    
    /**
     * Generate CSV report
     */
    public String generateCSVReport(String userEmail, LocalDate startDate, LocalDate endDate) throws Exception {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Expense> expenses = expenseRepository.findByUserIdAndExpenseDateBetween(
                user.getId(), startDate, endDate);
        
        StringWriter writer = new StringWriter();
        CSVWriter csvWriter = new CSVWriter(writer);
        
        // Write header
        String[] header = {"Date", "Title", "Category", "Amount", "Description", "Merchant", "Is Anomaly"};
        csvWriter.writeNext(header);
        
        // Write data
        for (Expense expense : expenses) {
            String[] data = {
                expense.getExpenseDate().toString(),
                expense.getTitle(),
                expense.getCategory() != null ? expense.getCategory().getName() : "N/A",
                String.valueOf(expense.getAmount()),
                expense.getDescription() != null ? expense.getDescription() : "",
                expense.getMerchantName() != null ? expense.getMerchantName() : "",
                expense.getIsAnomaly() ? "Yes" : "No"
            };
            csvWriter.writeNext(data);
        }
        
        csvWriter.close();
        return writer.toString();
    }
    
    /**
     * Import expenses from CSV
     */
    public int importExpensesFromCSV(String userEmail, List<String[]> csvData) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        int importedCount = 0;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        // Skip header row
        for (int i = 1; i < csvData.size(); i++) {
            try {
                String[] row = csvData.get(i);
                if (row.length < 4) continue; // Skip invalid rows
                
                Expense expense = new Expense();
                expense.setUser(user);
                expense.setExpenseDate(LocalDate.parse(row[0], formatter));
                expense.setTitle(row[1]);
                expense.setAmount(Double.parseDouble(row[3]));
                
                if (row.length > 4 && !row[4].isEmpty()) {
                    expense.setDescription(row[4]);
                }
                if (row.length > 5 && !row[5].isEmpty()) {
                    expense.setMerchantName(row[5]);
                }
                
                expenseRepository.save(expense);
                importedCount++;
            } catch (Exception e) {
                // Skip invalid rows
                System.err.println("Error importing row " + i + ": " + e.getMessage());
            }
        }
        
        return importedCount;
    }
}

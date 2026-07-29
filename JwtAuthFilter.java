package com.financeiro.service;

import com.financeiro.model.Transaction;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExportService {

    private static final DateTimeFormatter DATA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String[] COLUNAS = {"Data", "Descricao", "Categoria", "Tipo", "Valor"};

    public byte[] exportarExcel(List<Transaction> transacoes) {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Transacoes");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < COLUNAS.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(COLUNAS[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            BigDecimal totalReceitas = BigDecimal.ZERO;
            BigDecimal totalDespesas = BigDecimal.ZERO;

            for (Transaction t : transacoes) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(t.getData().format(DATA_FMT));
                row.createCell(1).setCellValue(t.getDescricao());
                row.createCell(2).setCellValue(t.getCategory().getNome());
                row.createCell(3).setCellValue(t.getTipo().name());
                row.createCell(4).setCellValue(t.getValor().doubleValue());

                if (t.getTipo().name().equals("RECEITA")) {
                    totalReceitas = totalReceitas.add(t.getValor());
                } else {
                    totalDespesas = totalDespesas.add(t.getValor());
                }
            }

            rowIdx++;
            Row totalReceitaRow = sheet.createRow(rowIdx++);
            totalReceitaRow.createCell(3).setCellValue("Total Receitas");
            totalReceitaRow.createCell(4).setCellValue(totalReceitas.doubleValue());

            Row totalDespesaRow = sheet.createRow(rowIdx++);
            totalDespesaRow.createCell(3).setCellValue("Total Despesas");
            totalDespesaRow.createCell(4).setCellValue(totalDespesas.doubleValue());

            Row saldoRow = sheet.createRow(rowIdx);
            saldoRow.createCell(3).setCellValue("Saldo");
            saldoRow.createCell(4).setCellValue(totalReceitas.subtract(totalDespesas).doubleValue());

            for (int i = 0; i < COLUNAS.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("Erro ao gerar Excel: " + e.getMessage(), e);
        }
    }

    public byte[] exportarPdf(List<Transaction> transacoes) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             PdfWriter writer = new PdfWriter(out);
             PdfDocument pdfDoc = new PdfDocument(writer);
             Document document = new Document(pdfDoc)) {

            document.add(new Paragraph("Relatorio Financeiro").setBold().setFontSize(16));
            document.add(new Paragraph(" "));

            Table table = new Table(UnitValue.createPercentArray(new float[]{2, 3, 2, 2, 2}))
                    .useAllAvailableWidth();

            for (String coluna : COLUNAS) {
                table.addHeaderCell(new Cell().add(new Paragraph(coluna).setBold()));
            }

            BigDecimal totalReceitas = BigDecimal.ZERO;
            BigDecimal totalDespesas = BigDecimal.ZERO;

            for (Transaction t : transacoes) {
                table.addCell(t.getData().format(DATA_FMT));
                table.addCell(t.getDescricao());
                table.addCell(t.getCategory().getNome());
                table.addCell(t.getTipo().name());
                table.addCell("R$ " + t.getValor().toPlainString());

                if (t.getTipo().name().equals("RECEITA")) {
                    totalReceitas = totalReceitas.add(t.getValor());
                } else {
                    totalDespesas = totalDespesas.add(t.getValor());
                }
            }

            document.add(table);
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Total Receitas: R$ " + totalReceitas.toPlainString()));
            document.add(new Paragraph("Total Despesas: R$ " + totalDespesas.toPlainString()));
            document.add(new Paragraph("Saldo: R$ " + totalReceitas.subtract(totalDespesas).toPlainString()).setBold());

            document.close();
            return out.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("Erro ao gerar PDF: " + e.getMessage(), e);
        }
    }
}

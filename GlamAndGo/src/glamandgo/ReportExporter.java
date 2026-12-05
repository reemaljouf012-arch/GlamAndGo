package glamandgo;

import java.io.*;
import java.nio.file.*;
import java.util.List;
import java.util.Map;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.*;

public final class ReportExporter {
    private ReportExporter() {}
    public enum Report {
        SALES("Sales Report", new String[]{"order_id","order_date","total_amount","status","payment_method","payment_status"}, new String[]{"Order ID","Date","Total (SAR)","Order status","Method","Payment status"}),
        APPOINTMENTS("Appointments Report", new String[]{"appointment_id","service_name","employee_name","appointment_date","appointment_time","service_price","status"}, new String[]{"ID","Service","Specialist","Date","Time","Price (SAR)","Status"}),
        INVENTORY("Inventory Report", new String[]{"product_id","product_name","category_name","price","quantity","is_active"}, new String[]{"ID","Product","Category","Price (SAR)","Stock","Active"});
        final String title; final String[] keys, headers;
        Report(String title,String[] keys,String[] headers){this.title=title;this.keys=keys;this.headers=headers;}
        public List<Map<String,Object>> load() throws java.sql.SQLException {
            return switch(this){case SALES -> DatabaseManager.getAllOrders(); case APPOINTMENTS -> DatabaseManager.getAllAppointments(); case INVENTORY -> DatabaseManager.getAllProducts();};
        }
    }
    public static void export(Report report, File file, boolean pdf) throws Exception {
        if (!UserAccount.isAdmin()) throw new SecurityException("Admin access required.");
        List<Map<String,Object>> rows=report.load();
        Path target=file.toPath().toAbsolutePath();
        Path temp=Files.createTempFile(target.getParent(),"glam-report-",".tmp");
        try { if(pdf) writePdf(report,rows,temp.toFile()); else writeExcel(report,rows,temp.toFile());
            Files.move(temp,target,StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(temp); }
    }
    private static void writeExcel(Report r,List<Map<String,Object>> rows,File file) throws IOException {
        try(XSSFWorkbook book=new XSSFWorkbook(); OutputStream out=new FileOutputStream(file)){
            Sheet sheet=book.createSheet(r.title); CellStyle header=book.createCellStyle();
            header.setFillForegroundColor(IndexedColors.ROSE.getIndex()); header.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font font=book.createFont(); font.setBold(true); header.setFont(font);
            Row first=sheet.createRow(0);
            for(int i=0;i<r.headers.length;i++){Cell c=first.createCell(i);c.setCellValue(r.headers[i]);c.setCellStyle(header);}
            int n=1; for(Map<String,Object> data:rows){Row row=sheet.createRow(n++);for(int i=0;i<r.keys.length;i++){Cell c=row.createCell(i);Object v=data.get(r.keys[i]);if(v instanceof Number number)c.setCellValue(number.doubleValue());else if(v instanceof Boolean b)c.setCellValue(b);else c.setCellValue(v==null?"":v.toString());}}
            sheet.createFreezePane(0,1); for(int i=0;i<r.keys.length;i++){sheet.autoSizeColumn(i);sheet.setColumnWidth(i,Math.min(12000,sheet.getColumnWidth(i)+512));}book.write(out);
        }
    }
    private static void line(PDPageContentStream stream,PDFont font,float size,float x,float y,String value) throws IOException {
        stream.beginText();stream.setFont(font,size);stream.newLineAtOffset(x,y);stream.showText(value);stream.endText();
    }
    private static String safe(PDFont font,String value) {StringBuilder b=new StringBuilder();value.codePoints().forEach(cp->{String c=new String(Character.toChars(cp));try{font.encode(c);b.append(c);}catch(Exception ex){b.append('?');}});return b.toString();}
    private static void writePdf(Report r,List<Map<String,Object>> rows,File file) throws IOException {
        try(PDDocument doc=new PDDocument()){
            PDFont font=new PDType1Font(Standard14Fonts.FontName.HELVETICA); PDFont bold=new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            int offset=0; do {PDPage page=new PDPage(new PDRectangle(842,595));doc.addPage(page);
                try(PDPageContentStream s=new PDPageContentStream(doc,page)){
                    s.setNonStrokingColor(new java.awt.Color(79, 29, 49));line(s,bold,22,30,550,"GLAM & GO | "+r.title);line(s,font,10,30,530,"Records: "+rows.size()+" | Page "+doc.getNumberOfPages());
                    float width=782f/r.keys.length; s.setNonStrokingColor(new java.awt.Color(234, 179, 196));s.addRect(30,490,782,26);s.fill();s.setNonStrokingColor(new java.awt.Color(57, 12, 31));
                    for(int i=0;i<r.headers.length;i++)line(s,bold,9,34+i*width,500,r.headers[i]);
                    float y=474; while(offset<rows.size()&&y>35){Map<String,Object> row=rows.get(offset++);for(int i=0;i<r.keys.length;i++){Object v=row.get(r.keys[i]);String val=safe(font,v==null?"":v.toString());while(!val.isEmpty()&&font.getStringWidth(val)*9/1000>width-8)val=val.substring(0,val.length()-1);line(s,font,9,34+i*width,y,val);}y-=19;}
                    if(rows.isEmpty())line(s,font,12,34,470,"No records found.");
                }
            }while(offset<rows.size());doc.save(file);
        }
    }
}

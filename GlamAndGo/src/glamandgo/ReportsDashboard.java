package glamandgo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import static glamandgo.Theme.*;

public class ReportsDashboard extends JPanel {
    private final JLabel status=label("Choose a report and file format.",text(14),PINK_800);
    private final java.util.List<JButton> buttons=new java.util.ArrayList<>();
    public ReportsDashboard(){
        setOpaque(false);setLayout(new BoxLayout(this,BoxLayout.Y_AXIS));setBorder(new EmptyBorder(12,12,24,12));
        for(ReportExporter.Report report:ReportExporter.Report.values()){
            JPanel card=new JPanel(new BorderLayout(12,12));card.setBackground(Color.WHITE);card.setBorder(new EmptyBorder(22,24,22,24));card.setMaximumSize(new Dimension(Integer.MAX_VALUE,125));
            card.add(label(report.title,heading(23),PINK_950),BorderLayout.NORTH);
            JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));actions.setOpaque(false);
            for(boolean pdf:new boolean[]{false,true}){PillButton button=new PillButton(pdf?"Export PDF":"Export Excel",14f,20,10).style(PINK_800,Color.WHITE,null,PINK_950);buttons.add(button);button.addActionListener(e->export(report,pdf));actions.add(button);}
            card.add(actions,BorderLayout.CENTER);add(card);add(Box.createVerticalStrut(16));
        }
        status.setAlignmentX(Component.LEFT_ALIGNMENT);add(status);add(Box.createVerticalGlue());
    }
    private void export(ReportExporter.Report report,boolean pdf){
        if(!UserAccount.isAdmin())return;
        String ext=pdf?"pdf":"xlsx";JFileChooser chooser=new JFileChooser();chooser.setDialogTitle("Save "+report.title);chooser.setFileFilter(new FileNameExtensionFilter(ext.toUpperCase()+" files",ext));chooser.setSelectedFile(new File(report.title.replace(' ','_')+"."+ext));
        if(chooser.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;
        File chosen=chooser.getSelectedFile();final File file=chosen.getName().toLowerCase(java.util.Locale.ROOT).endsWith("."+ext)?chosen:new File(chosen.getPath()+"."+ext);
        if(file.exists()&&JOptionPane.showConfirmDialog(this,"Replace existing file?","Export",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        buttons.forEach(b->b.setEnabled(false));status.setText("Exporting report...");
        new SwingWorker<Void,Void>(){
            protected Void doInBackground() throws Exception {ReportExporter.export(report,file,pdf);return null;}
            protected void done(){buttons.forEach(b->b.setEnabled(true));try{get();status.setText("Report saved successfully.");JOptionPane.showMessageDialog(ReportsDashboard.this,"Saved to: "+file.getAbsolutePath());}catch(Exception ex){status.setText("Export failed.");Throwable cause=ex.getCause()==null?ex:ex.getCause();JOptionPane.showMessageDialog(ReportsDashboard.this,cause.toString(),"Export error",JOptionPane.ERROR_MESSAGE);}}
        }.execute();
    }
}

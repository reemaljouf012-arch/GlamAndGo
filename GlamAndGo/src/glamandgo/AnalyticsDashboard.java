package glamandgo;

import java.awt.*;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import static glamandgo.Theme.*;

public final class AnalyticsDashboard extends JPanel {
    private final JPanel charts = new JPanel(new GridLayout(2, 2, 16, 16));
    private final JLabel status = label("", text(14), PINK_700);
    private final PillButton refreshButton = new PillButton("Refresh", 15, 22, 10)
            .style(PINK_700, Color.WHITE, null, PINK_600);
    private SwingWorker<List<List<Map<String,Object>>>, Void> worker;

    public AnalyticsDashboard() {
        super(new BorderLayout(0, 16));
        setBackground(new Color(0xFFFAFC));
        setBorder(new EmptyBorder(16, 16, 16, 16));
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(status, BorderLayout.CENTER);
        toolbar.add(refreshButton, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);
        charts.setOpaque(false);
        charts.setPreferredSize(new Dimension(900, 700));
        JScrollPane scroll = new JScrollPane(charts);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(getBackground());
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        add(scroll, BorderLayout.CENTER);
        refreshButton.addActionListener(e -> refresh());
    }

    public void refresh() {
        if (!UserAccount.isAdmin()) return;
        if (worker != null && !worker.isDone()) return;
        refreshButton.setEnabled(false);
        status.setText("Loading analytics...");
        worker = new SwingWorker<>() {
            @Override protected List<List<Map<String,Object>>> doInBackground() throws Exception {
                return List.of(DatabaseManager.analyticsMonthlySales(),
                        DatabaseManager.analyticsTopProducts(),
                        DatabaseManager.analyticsAppointmentStatus(),
                        DatabaseManager.analyticsPopularServices());
            }
            @Override protected void done() {
                try {
                    List<List<Map<String,Object>>> data = get();
                    if (!UserAccount.isAdmin()) return;
                    render(data);
                    status.setText("Paid sales and non-cancelled bookings | All amounts in SAR");
                } catch (Exception ex) {
                    status.setText("Unable to load analytics. Please refresh.");
                    ex.printStackTrace();
                } finally { refreshButton.setEnabled(true); }
            }
        };
        worker.execute();
    }

    private void render(List<List<Map<String,Object>>> data) {
        DefaultCategoryDataset monthly = new DefaultCategoryDataset();
        YearMonth now = YearMonth.now();
        for (int i=5; i>=0; i--) monthly.addValue(0, "Revenue", now.minusMonths(i).toString());
        for (Map<String,Object> row : data.get(0))
            monthly.addValue((Number) row.get("value"), "Revenue", row.get("label").toString());
        JFreeChart revenue = ChartFactory.createLineChart("Monthly Sales", "Month", "SAR", monthly,
                PlotOrientation.VERTICAL, false, true, false);
        LineAndShapeRenderer line = (LineAndShapeRenderer) revenue.getCategoryPlot().getRenderer();
        line.setSeriesPaint(0, PINK_700);
        line.setSeriesStroke(0, new BasicStroke(3f));
        line.setSeriesShapesVisible(0, true);
        DefaultPieDataset<String> pie = new DefaultPieDataset<>();
        for (Map<String,Object> row : data.get(2))
            pie.setValue(row.get("label").toString(), (Number) row.get("value"));
        JFreeChart bookings = ChartFactory.createPieChart("Appointment Status", pie, true, true, false);
        PiePlot<?> plot = (PiePlot<?>) bookings.getPlot();
        plot.setSectionPaint("Upcoming", PINK_400);
        plot.setSectionPaint("Completed", PINK_700);
        plot.setSectionPaint("Cancelled", PINK_200);
        plot.setLabelFont(text(12));
        plot.setLabelBackgroundPaint(Color.WHITE);
        charts.removeAll();
        charts.add(card(revenue));
        charts.add(card(bar("Top Selling Products", "Units sold", data.get(1))));
        charts.add(card(bookings));
        charts.add(card(bar("Most Booked Services", "Bookings", data.get(3))));
        charts.revalidate();
        charts.repaint();
    }

    private JFreeChart bar(String title, String axis, List<Map<String,Object>> rows) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map<String,Object> row : rows)
            dataset.addValue((Number) row.get("value"), axis, row.get("label").toString());
        JFreeChart chart = ChartFactory.createBarChart(title, "", axis, dataset,
                PlotOrientation.HORIZONTAL, false, true, false);
        BarRenderer renderer = (BarRenderer) chart.getCategoryPlot().getRenderer();
        renderer.setSeriesPaint(0, PINK_500);
        renderer.setShadowVisible(false);
        return chart;
    }

    private JComponent card(JFreeChart chart) {
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(heading(20));
        chart.getTitle().setPaint(PINK_900);
        chart.getPlot().setBackgroundPaint(Color.WHITE);
        chart.getPlot().setOutlineVisible(false);
        chart.getPlot().setNoDataMessage("No data available");
        if (chart.getLegend()!=null) chart.getLegend().setItemFont(text(12));
        if (chart.getPlot() instanceof CategoryPlot p) {
            p.setRangeGridlinePaint(PINK_200);
            p.getDomainAxis().setTickLabelFont(text(11));
            p.getRangeAxis().setTickLabelFont(text(11));
            p.getDomainAxis().setLabelFont(text(12));
            p.getRangeAxis().setLabelFont(text(12));
        }
        RoundedPanel card = new RoundedPanel(24, Color.WHITE, true);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(14,14,14,14));
        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(new Dimension(420, 310));
        card.add(panel, BorderLayout.CENTER);
        return card;
    }
}

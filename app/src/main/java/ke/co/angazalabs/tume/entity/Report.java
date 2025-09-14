package ke.co.angazalabs.tume.entity;

public class Report {
    private String report_name;
    private int report_id;

    public Report(String report_name, int report_id) {
        this.report_name = report_name;
        this.report_id = report_id;
    }

    public String getReport_name() {
        return report_name;
    }

    public void setReport_name(String report_name) {
        this.report_name = report_name;
    }

    public int getReport_id() {
        return report_id;
    }

    public void setReport_id(int report_id) {
        this.report_id = report_id;
    }
}

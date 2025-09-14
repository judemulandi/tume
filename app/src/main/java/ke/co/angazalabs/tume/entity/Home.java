package ke.co.angazalabs.tume.entity;

public class Home {
    private int card_id;
    private String card_name;
    private String card_summary;
    private int card_image;

    public Home(int card_id, String card_name, String card_summary, int card_image) {
        this.card_id = card_id;
        this.card_name = card_name;
        this.card_summary = card_summary;
        this.card_image = card_image;
    }

    public int getCard_id() {
        return card_id;
    }

    public void setCard_id(int card_id) {
        this.card_id = card_id;
    }

    public String getCard_name() {
        return card_name;
    }

    public void setCard_name(String card_name) {
        this.card_name = card_name;
    }

    public String getCard_summary() {
        return card_summary;
    }

    public void setCard_summary(String card_summary) {
        this.card_summary = card_summary;
    }

    public int getCard_image() {
        return card_image;
    }

    public void setCard_image(int card_image) {
        this.card_image = card_image;
    }
}

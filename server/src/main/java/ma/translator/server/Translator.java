package ma.translator.server;

public class Translator {
    private String text;
    private String translation;

    public Translator() { }

    public Translator(String text, String translation) {
        this.text = text;
        this.translation = translation;
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getTranslation() { return translation; }
    public void setTranslation(String translation) { this.translation = translation; }
}
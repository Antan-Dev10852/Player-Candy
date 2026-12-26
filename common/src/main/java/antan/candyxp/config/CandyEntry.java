package antan.candyxp.config;

public final class CandyEntry {
    public boolean enabled = true;
    public XpMode mode = XpMode.POINTS;
    public int amount = 10;
    public int consume = 1;

    public CandyEntry() {
    }

    public CandyEntry(XpMode mode, int amount) {
        this.mode = mode;
        this.amount = amount;
    }

    void validate() {
        if (mode == null) {
            mode = XpMode.POINTS;
        }
        amount = Math.max(0, Math.min(amount, 1_000_000));
        consume = Math.max(1, Math.min(consume, 64));
    }
}

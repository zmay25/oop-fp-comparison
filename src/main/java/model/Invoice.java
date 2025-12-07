package model;

/**
 * Invoice model for discount engine testing.
 */
public record Invoice(Tier tier, double total, int itemCount, boolean isReferral) {
    
    public Invoice(Tier tier, double total) {
        this(tier, total, 1, false);
    }
    
    public Invoice(Tier tier, double total, int itemCount) {
        this(tier, total, itemCount, false);
    }
    
    public Tier getTier() { return tier; }
    public double getTotal() { return total; }
    public int getItemCount() { return itemCount; }
    public boolean isReferral() { return isReferral; }
}

package sep.parking.app.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "parking_zones")
public class ParkingZone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(name = "price_per_hour", nullable = false)
    private BigDecimal pricePerHour;

    @Column(nullable = false)
    private String currency = "RSD";

    @Column(name = "min_duration_minutes", nullable = false)
    private int minDurationMinutes;

    @Column(name = "max_duration_minutes", nullable = false)
    private int maxDurationMinutes;

    @Column(name = "max_extensions", nullable = false)
    private int maxExtensions;

    @Column(name = "extension_allowed", nullable = false)
    private boolean extensionAllowed;

    @Column(nullable = false)
    private boolean active;

    public ParkingZone() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public BigDecimal getPricePerHour() { return pricePerHour; }
    public void setPricePerHour(BigDecimal pricePerHour) { this.pricePerHour = pricePerHour; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public int getMinDurationMinutes() { return minDurationMinutes; }
    public void setMinDurationMinutes(int minDurationMinutes) { this.minDurationMinutes = minDurationMinutes; }

    public int getMaxDurationMinutes() { return maxDurationMinutes; }
    public void setMaxDurationMinutes(int maxDurationMinutes) { this.maxDurationMinutes = maxDurationMinutes; }

    public int getMaxExtensions() { return maxExtensions; }
    public void setMaxExtensions(int maxExtensions) { this.maxExtensions = maxExtensions; }

    public boolean isExtensionAllowed() { return extensionAllowed; }
    public void setExtensionAllowed(boolean extensionAllowed) { this.extensionAllowed = extensionAllowed; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}

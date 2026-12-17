package com.herocycles.config;

import com.herocycles.entity.*;
import com.herocycles.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Ensures demo accounts and sample catalog exist on clean databases (e.g., H2 tests or fresh MySQL).
 * Also reconciles demo user BCrypt passwords if SQL seed hashes differ.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ComponentRepository componentRepository;
    private final PriceHistoryRepository priceHistoryRepository;
    private final BicycleConfigurationRepository configurationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      ComponentRepository componentRepository,
                      PriceHistoryRepository priceHistoryRepository,
                      BicycleConfigurationRepository configurationRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.componentRepository = componentRepository;
        this.priceHistoryRepository = priceHistoryRepository;
        this.configurationRepository = configurationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        User admin = ensureUser("admin", "admin@herocycles.com", "Rajesh Sharma (Pricing Admin)", Role.ADMIN, "Admin@123");
        User sales1 = ensureUser("sales1", "priya.verma@herocycles.com", "Priya Verma (Senior Sales)", Role.SALESPERSON, "Sales@123");
        ensureUser("sales2", "amit.kumar@herocycles.com", "Amit Kumar (Dealer Sales)", Role.SALESPERSON, "Sales@123");

        if (componentRepository.count() == 0) {
            seedCatalogAndConfigurations(admin, sales1);
        }
    }

    private User ensureUser(String username, String email, String fullName, Role role, String rawPassword) {
        return userRepository.findByUsernameIgnoreCase(username)
                .map(existing -> {
                    if (!passwordEncoder.matches(rawPassword, existing.getPasswordHash())) {
                        existing.setPasswordHash(passwordEncoder.encode(rawPassword));
                        return userRepository.save(existing);
                    }
                    return existing;
                })
                .orElseGet(() -> {
                    User u = new User();
                    u.setUsername(username);
                    u.setEmail(email);
                    u.setFullName(fullName);
                    u.setRole(role);
                    u.setActive(true);
                    u.setPasswordHash(passwordEncoder.encode(rawPassword));
                    return userRepository.save(u);
                });
    }

    private void seedCatalogAndConfigurations(User admin, User sales1) {
        com.herocycles.entity.Component steelFrame = createComponentWithHistory(
                "FRM-STL-26", "Steel Frame", ComponentType.FRAME,
                "Heavy-duty TIG-welded high-tensile steel frame for daily & commuter bicycles.",
                "DISC_OR_RIM", new BigDecimal("2000.00"), new BigDecimal("2200.00"),
                "Raw steel tube supplier adjustment", admin, ComponentStatus.ACTIVE);

        com.herocycles.entity.Component alloyFrame = createComponentWithHistory(
                "FRM-ALU-27", "Alloy Mountain Frame 27.5\"", ComponentType.FRAME,
                "Lightweight 6061 aluminum alloy MTB frame with internal cable routing.",
                "DISC_ONLY", new BigDecimal("4000.00"), new BigDecimal("4250.00"),
                "Mid-year aluminum alloy revision", admin, ComponentStatus.ACTIVE);

        createSimpleComponent("FRM-CRB-29", "Carbon Pro Road Frame", ComponentType.FRAME,
                "Aerodynamic carbon-composite racing frame for high-performance builds.",
                "DISC_ONLY", new BigDecimal("9800.00"), admin, ComponentStatus.ACTIVE);

        createSimpleComponent("FRM-CLB-24", "Classic City Step-Through", ComponentType.FRAME,
                "Ergonomic step-through steel frame built for comfortable urban rides.",
                "RIM_ONLY", new BigDecimal("1950.00"), admin, ComponentStatus.INACTIVE);

        com.herocycles.entity.Component gear21 = createComponentWithHistory(
                "GER-021-SH", "21-Speed Gear", ComponentType.GEAR_SET,
                "Precision 3x7 Shimano-compatible drivetrain with rapid-fire shifters.",
                "UNIVERSAL", new BigDecimal("1550.00"), new BigDecimal("1700.00"),
                "Import tariff & cassette cost update", admin, ComponentStatus.ACTIVE);

        createSimpleComponent("GER-007-SH", "7-Speed Tourney Gear Set", ComponentType.GEAR_SET,
                "Reliable 7-speed rear derailleur kit ideal for city and hybrid cycles.",
                "UNIVERSAL", new BigDecimal("1150.00"), admin, ComponentStatus.ACTIVE);

        createSimpleComponent("GER-001-SS", "Single-Speed Drivetrain", ComponentType.GEAR_SET,
                "Low-maintenance heavy-duty single-speed freewheel and chain assembly.",
                "UNIVERSAL", new BigDecimal("650.00"), admin, ComponentStatus.ACTIVE);

        com.herocycles.entity.Component gear27 = createSimpleComponent("GER-027-PR", "27-Speed Deore Pro Set", ComponentType.GEAR_SET,
                "High-torque 3x9 mountain drivetrain with hollowtech crankset.",
                "UNIVERSAL", new BigDecimal("3450.00"), admin, ComponentStatus.ACTIVE);

        com.herocycles.entity.Component premiumTyre = createComponentWithHistory(
                "TYR-PRM-26", "Premium Tyre", ComponentType.TYRES,
                "Puncture-resistant nylon compound all-terrain commuter tyre pair.",
                "UNIVERSAL", new BigDecimal("210.00"), new BigDecimal("230.00"),
                "Rubber compound cost increase", admin, ComponentStatus.ACTIVE);

        com.herocycles.entity.Component mtbTyre = createSimpleComponent("TYR-MTB-27", "Knobby MTB Grip Tyre Pair", ComponentType.TYRES,
                "Deep-tread off-road mountain bike tyres with reinforced sidewalls.",
                "UNIVERSAL", new BigDecimal("890.00"), admin, ComponentStatus.ACTIVE);

        createSimpleComponent("TYR-SLK-29", "Road Slick Kevlar Tyre Pair", ComponentType.TYRES,
                "Low rolling-resistance Kevlar-belted road racing tyres.",
                "UNIVERSAL", new BigDecimal("1450.00"), admin, ComponentStatus.ACTIVE);

        com.herocycles.entity.Component discBrake = createSimpleComponent("BRK-DSC-01", "Disc Brake", ComponentType.BRAKES,
                "Dual mechanical 160mm stainless steel rotor disc brake assembly.",
                "DISC", new BigDecimal("550.00"), admin, ComponentStatus.ACTIVE);

        com.herocycles.entity.Component hydBrake = createSimpleComponent("BRK-HYD-02", "Hydraulic Disc Brake Pro", ComponentType.BRAKES,
                "Mineral-oil hydraulic disc brakes with precision modulation.",
                "DISC", new BigDecimal("1650.00"), admin, ComponentStatus.ACTIVE);

        createSimpleComponent("BRK-VBR-01", "Alloy V-Brake Set", ComponentType.BRAKES,
                "Lightweight linear-pull alloy rim brake calipers with dual-compound pads.",
                "RIM", new BigDecimal("380.00"), admin, ComponentStatus.ACTIVE);

        com.herocycles.entity.Component riserBar = createSimpleComponent("HND-RIS-01", "Ergonomic Riser Handlebar", ComponentType.HANDLEBAR,
                "640mm alloy riser bar with anti-slip rubberized grips.",
                "UNIVERSAL", new BigDecimal("490.00"), admin, ComponentStatus.ACTIVE);

        createSimpleComponent("HND-DRP-02", "Aero Drop Handlebar", ComponentType.HANDLEBAR,
                "420mm compact alloy drop bar with cushioned EVA handlebar tape.",
                "UNIVERSAL", new BigDecimal("920.00"), admin, ComponentStatus.ACTIVE);

        com.herocycles.entity.Component gelSeat = createSimpleComponent("SAT-COM-01", "Gel Comfort Saddle", ComponentType.SEAT,
                "Dual-density memory gel saddle with shock-absorbing elastomer springs.",
                "UNIVERSAL", new BigDecimal("420.00"), admin, ComponentStatus.ACTIVE);

        createSimpleComponent("SAT-RAC-02", "Pro Racing Narrow Saddle", ComponentType.SEAT,
                "Ventilated ergonomic racing saddle with chromoly rails.",
                "UNIVERSAL", new BigDecimal("780.00"), admin, ComponentStatus.ACTIVE);

        com.herocycles.entity.Component ledLight = createSimpleComponent("ACC-LED-01", "USB Rechargeable LED Light", ComponentType.ACCESSORY,
                "350-lumen front headlight + rear safety strobe with IPX5 waterproofing.",
                "UNIVERSAL", new BigDecimal("350.00"), admin, ComponentStatus.ACTIVE);

        createSimpleComponent("ACC-MUD-01", "Full-Coverage Mudguard Set", ComponentType.ACCESSORY,
                "Shatterproof polycarbonate front and rear mudguards with stay rods.",
                "UNIVERSAL", new BigDecimal("280.00"), admin, ComponentStatus.ACTIVE);

        createSimpleComponent("ACC-LCK-01", "Heavy-Duty Braided Cable Lock", ComponentType.ACCESSORY,
                "12mm coiled steel cable lock with dust cover and 2 laser-cut keys.",
                "UNIVERSAL", new BigDecimal("310.00"), admin, ComponentStatus.ACTIVE);

        if (configurationRepository.count() == 0) {
            seedSampleConfigurations(sales1, steelFrame, gear21, premiumTyre, discBrake, alloyFrame, gear27, mtbTyre, hydBrake, riserBar, gelSeat, ledLight);
        }
    }

    private com.herocycles.entity.Component createComponentWithHistory(
            String code, String name, ComponentType type, String desc, String compat,
            BigDecimal oldPrice, BigDecimal currentPrice, String reason,
            User admin, ComponentStatus status) {

        com.herocycles.entity.Component c = new com.herocycles.entity.Component();
        c.setComponentCode(code);
        c.setName(name);
        c.setComponentType(type);
        c.setDescription(desc);
        c.setCompatibilitySpec(compat);
        c.setCurrentPrice(currentPrice);
        c.setStatus(status);
        c = componentRepository.save(c);

        LocalDateTime q1 = LocalDateTime.now().minusMonths(4);
        LocalDateTime mid = LocalDateTime.now().minusMonths(1);

        PriceHistory oldPh = new PriceHistory();
        oldPh.setComponent(c);
        oldPh.setPrice(oldPrice);
        oldPh.setEffectiveFrom(q1);
        oldPh.setEffectiveTo(mid);
        oldPh.setChangedBy(admin);
        oldPh.setChangeReason("Initial catalog pricing");
        priceHistoryRepository.save(oldPh);

        PriceHistory currPh = new PriceHistory();
        currPh.setComponent(c);
        currPh.setPrice(currentPrice);
        currPh.setEffectiveFrom(mid);
        currPh.setEffectiveTo(null);
        currPh.setChangedBy(admin);
        currPh.setChangeReason(reason);
        priceHistoryRepository.save(currPh);

        return c;
    }

    private com.herocycles.entity.Component createSimpleComponent(
            String code, String name, ComponentType type, String desc, String compat,
            BigDecimal price, User admin, ComponentStatus status) {

        com.herocycles.entity.Component c = new com.herocycles.entity.Component();
        c.setComponentCode(code);
        c.setName(name);
        c.setComponentType(type);
        c.setDescription(desc);
        c.setCompatibilitySpec(compat);
        c.setCurrentPrice(price);
        c.setStatus(status);
        c = componentRepository.save(c);

        PriceHistory ph = new PriceHistory();
        ph.setComponent(c);
        ph.setPrice(price);
        ph.setEffectiveFrom(LocalDateTime.now().minusMonths(3));
        ph.setEffectiveTo(null);
        ph.setChangedBy(admin);
        ph.setChangeReason("Initial catalog pricing");
        priceHistoryRepository.save(ph);

        return c;
    }

    private void seedSampleConfigurations(User sales1,
                                          com.herocycles.entity.Component steelFrame,
                                          com.herocycles.entity.Component gear21,
                                          com.herocycles.entity.Component premiumTyre,
                                          com.herocycles.entity.Component discBrake,
                                          com.herocycles.entity.Component alloyFrame,
                                          com.herocycles.entity.Component gear27,
                                          com.herocycles.entity.Component mtbTyre,
                                          com.herocycles.entity.Component hydBrake,
                                          com.herocycles.entity.Component riserBar,
                                          com.herocycles.entity.Component gelSeat,
                                          com.herocycles.entity.Component ledLight) {
        // Historical Q1 configuration preserving old prices (₹4,310)
        BicycleConfiguration hist = new BicycleConfiguration();
        hist.setConfigCode("HC-CFG-2026-0001");
        hist.setConfigurationName("Hero Ranger Commuter Q1 Edition");
        hist.setCreatedBy(sales1);
        hist.setNotes("Historical Q1 quote demonstrating preserved original prices even after price increases.");
        hist.setTotalPrice(new BigDecimal("4310.00"));
        hist.setCreatedAt(LocalDateTime.now().minusMonths(4));
        hist.addItem(buildSnapshotItem(steelFrame, new BigDecimal("2000.00")));
        hist.addItem(buildSnapshotItem(gear21, new BigDecimal("1550.00")));
        hist.addItem(buildSnapshotItem(premiumTyre, new BigDecimal("210.00")));
        hist.addItem(buildSnapshotItem(discBrake, new BigDecimal("550.00")));
        configurationRepository.save(hist);

        // Current standard build matching prompt example (₹4,680)
        BicycleConfiguration current = new BicycleConfiguration();
        current.setConfigCode("HC-CFG-2026-0002");
        current.setConfigurationName("Hero Sprint Urban Disc 21S");
        current.setCreatedBy(sales1);
        current.setNotes("Standard 21-speed disc brake commuter build.");
        current.setTotalPrice(new BigDecimal("4680.00"));
        current.addItem(buildSnapshotItem(steelFrame, steelFrame.getCurrentPrice()));
        current.addItem(buildSnapshotItem(gear21, gear21.getCurrentPrice()));
        current.addItem(buildSnapshotItem(premiumTyre, premiumTyre.getCurrentPrice()));
        current.addItem(buildSnapshotItem(discBrake, discBrake.getCurrentPrice()));
        configurationRepository.save(current);

        // Premium MTB build (₹11,500)
        BicycleConfiguration mtb = new BicycleConfiguration();
        mtb.setConfigCode("HC-CFG-2026-0003");
        mtb.setConfigurationName("Hero Octane Trail Master 27.5\"");
        mtb.setCreatedBy(sales1);
        mtb.setNotes("Premium alloy MTB build with hydraulic brakes and LED kit.");
        mtb.setTotalPrice(new BigDecimal("11500.00"));
        List.of(alloyFrame, gear27, mtbTyre, hydBrake, riserBar, gelSeat, ledLight)
                .forEach(comp -> mtb.addItem(buildSnapshotItem(comp, comp.getCurrentPrice())));
        configurationRepository.save(mtb);
    }

    private ConfigurationItem buildSnapshotItem(com.herocycles.entity.Component comp, BigDecimal price) {
        ConfigurationItem item = new ConfigurationItem();
        item.setComponent(comp);
        item.setComponentNameSnapshot(comp.getName());
        item.setComponentTypeSnapshot(comp.getComponentType());
        item.setUnitPrice(price);
        item.setQuantity(1);
        item.setLineTotal(price);
        return item;
    }
}

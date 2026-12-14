package com.devora.smp;

import com.devora.smp.commands.*;
import com.devora.smp.listeners.JoinQuitListener;
import com.devora.smp.listeners.ShopListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class DeVoraSMP extends JavaPlugin {
    private EconomyManager economy;
    private HomeManager homes;
    private TpaManager tpa;
    private AhManager ah;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.economy = new EconomyManager(this);
        this.homes = new HomeManager(this);
        this.tpa = new TpaManager();
        this.ah = new AhManager(this);

        // Команды
        getCommand("bal").setExecutor(new BalCommand(this));
        getCommand("shop").setExecutor(new ShopCommand(this));
        getCommand("ah").setExecutor(new AhCommand(this));
        getCommand("sell").setExecutor(new SellCommand(this));
        getCommand("tpa").setExecutor(new TpaCommand(this));
        getCommand("tpaccept").setExecutor(new TpAcceptCommand(this));
        getCommand("tpdeny").setExecutor(new TpDenyCommand(this));
        getCommand("sethome").setExecutor(new SetHomeCommand(this));
        getCommand("home").setExecutor(new HomeCommand(this));
        getCommand("delhome").setExecutor(new DelHomeCommand(this));

        // Слушатели
        getServer().getPluginManager().registerEvents(new JoinQuitListener(this), this);
        getServer().getPluginManager().registerEvents(new ShopListener(this), this);

        // TAB + скорборд
        new TabManager(this).start();
        new ScoreboardManager(this).start();

        getLogger().info("DeVoraSMP включён");
    }

    @Override
    public void onDisable() {
        if (economy != null) economy.save();
        if (homes != null) homes.save();
        if (ah != null) ah.save();
    }

    public EconomyManager economy() { return economy; }
    public HomeManager homes() { return homes; }
    public TpaManager tpa() { return tpa; }
    public AhManager ah() { return ah; }
}

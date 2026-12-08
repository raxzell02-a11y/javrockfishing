package id.my.javrock.fish;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class FishCommands implements CommandExecutor {

    private final ConfigManager configManager;
    private final ItemFactory itemFactory;
    private final GuiManager guiManager;
    private final NpcTradeManager npcTradeManager;
    private final Economy economy;

    public FishCommands(ConfigManager configManager, ItemFactory itemFactory, GuiManager guiManager, NpcTradeManager npcTradeManager, Economy economy) {
        this.configManager = configManager;
        this.itemFactory = itemFactory;
        this.guiManager = guiManager;
        this.npcTradeManager = npcTradeManager;
        this.economy = economy;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String cmd = command.getName().toLowerCase();

        switch (cmd) {
            case "fishing" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Command ini hanya untuk player.");
                    return true;
                }
                guiManager.openMainMenu(player);
                return true;
            }
            case "sellfish" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Command ini hanya untuk player.");
                    return true;
                }
                handleSellFish(player);
                return true;
            }
            case "fpos1" -> {
                if (!(sender instanceof Player player)) return true;
                if (!player.hasPermission("javrockfish.admin")) {
                    player.sendMessage(TextUtil.parse("<red>" + TextUtil.toSmallCaps("kamu tidak punya izin!")));
                    return true;
                }
                configManager.setPos1(player.getLocation());
                player.sendMessage(TextUtil.parse("<green>" + TextUtil.toSmallCaps("posisi 1 area mancing berhasil disimpan di koordinat kamu!")));
                return true;
            }
            case "fpos2" -> {
                if (!(sender instanceof Player player)) return true;
                if (!player.hasPermission("javrockfish.admin")) {
                    player.sendMessage(TextUtil.parse("<red>" + TextUtil.toSmallCaps("kamu tidak punya izin!")));
                    return true;
                }
                configManager.setPos2(player.getLocation());
                player.sendMessage(TextUtil.parse("<green>" + TextUtil.toSmallCaps("posisi 2 area mancing berhasil disimpan dan zona aktif!")));
                return true;
            }
            case "fishnpc" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Command ini hanya untuk player.");
                    return true;
                }
                if (!player.hasPermission("javrockfish.admin")) {
                    player.sendMessage(TextUtil.parse("<red>" + TextUtil.toSmallCaps("kamu tidak punya izin!")));
                    return true;
                }
                if (args.length > 0 && args[0].equalsIgnoreCase("remove")) {
                    int removed = npcTradeManager.removeNearbyFishNpcs(player.getLocation(), 5.0);
                    player.sendMessage(TextUtil.parse("<yellow>" + TextUtil.toSmallCaps("menghapus " + removed + " npc pandai pancing di sekitar kamu.")));
                    return true;
                }
                npcTradeManager.spawnFishNpc(player.getLocation());
                player.sendMessage(TextUtil.parse("<green>" + TextUtil.toSmallCaps("npc villager upgrade pancingan berhasil dibuat di posisimu! gunakan /fishnpc remove untuk menghapus.")));
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_YES, 1f, 1f);
                return true;
            }
            case "javrockfish" -> {
                if (!sender.hasPermission("javrockfish.admin")) {
                    sender.sendMessage(TextUtil.parse("<red>" + TextUtil.toSmallCaps("kamu tidak punya izin!")));
                    return true;
                }
                handleAdminCommand(sender, args);
                return true;
            }
        }
        return false;
    }

    private void handleSellFish(Player player) {
        PlayerInventory inv = player.getInventory();
        int totalFishSold = 0;
        double totalEarnings = 0.0;

        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack item = inv.getItem(i);
            String fishId = itemFactory.getFishId(item);
            if (fishId != null) {
                FishModels.RareFish fish = configManager.getFishes().get(fishId);
                if (fish != null) {
                    int qty = item.getAmount();
                    totalFishSold += qty;
                    totalEarnings += fish.price() * qty;
                    inv.setItem(i, null);
                }
            }
        }

        if (totalFishSold == 0) {
            player.sendMessage(TextUtil.parse("<red>" + TextUtil.toSmallCaps("tidak ada ikan langka di inventory kamu untuk dijual!")));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return;
        }

        if (economy != null) {
            economy.depositPlayer(player, totalEarnings);
        }
        player.sendMessage(TextUtil.parse("<green>" + TextUtil.toSmallCaps("berhasil menjual " + totalFishSold + " ikan langka seharga ")
                + "<yellow>$" + String.format("%.2f", totalEarnings) + "!"));
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1.2f);
    }

    private void handleAdminCommand(CommandSender sender, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(TextUtil.parse("<gold>=== ᴊᴀᴠʀᴏᴄᴋꜰɪꜱʜ ᴀᴅᴍɪɴ ==="));
            sender.sendMessage(TextUtil.parse("<yellow>/fishnpc [remove] <gray>- Spawn / hapus Villager NPC upgrade"));
            sender.sendMessage(TextUtil.parse("<yellow>/jfish reload <gray>- Muat ulang config.yml"));
            sender.sendMessage(TextUtil.parse("<yellow>/jfish giverod <player> <1-4> <gray>- Beri pancingan tier"));
            sender.sendMessage(TextUtil.parse("<yellow>/jfish givebait <player> <jumlah> <gray>- Beri umpan mancing"));
            sender.sendMessage(TextUtil.parse("<yellow>/jfish givecrystal <player> <jumlah> <gray>- Beri item upgrade pancingan"));
            sender.sendMessage(TextUtil.parse("<yellow>/jfish givefish <player> <id_ikan> [jumlah] <gray>- Beri ikan langka"));
            sender.sendMessage(TextUtil.parse("<yellow>/jfish clearzone <gray>- Hapus batas zona fpos1/fpos2"));
            return;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                configManager.loadAll();
                sender.sendMessage(TextUtil.parse("<green>" + TextUtil.toSmallCaps("konfigurasi javrockfish berhasil di-reload!")));
            }
            case "clearzone" -> {
                configManager.clearZone();
                sender.sendMessage(TextUtil.parse("<yellow>" + TextUtil.toSmallCaps("zona memancing berhasil dinonaktifkan!")));
            }
            case "giverod" -> {
                if (args.length < 3) {
                    sender.sendMessage(TextUtil.parse("<red>Gunakan: /jfish giverod <player> <1-4>"));
                    return;
                }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    sender.sendMessage(TextUtil.parse("<red>Player tidak ditemukan."));
                    return;
                }
                int tier;
                try {
                    tier = Integer.parseInt(args[2]);
                } catch (NumberFormatException e) {
                    sender.sendMessage(TextUtil.parse("<red>Tier harus angka 1 sampai 4."));
                    return;
                }
                FishModels.RodTier rod = configManager.getRods().get(tier);
                if (rod == null) {
                    sender.sendMessage(TextUtil.parse("<red>Tier pancingan tidak valid."));
                    return;
                }
                target.getInventory().addItem(itemFactory.createRod(rod));
                sender.sendMessage(TextUtil.parse("<green>Memberikan pancingan tier " + tier + " ke " + target.getName()));
            }
            case "givebait" -> {
                if (args.length < 3) {
                    sender.sendMessage(TextUtil.parse("<red>Gunakan: /jfish givebait <player> <jumlah>"));
                    return;
                }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    sender.sendMessage(TextUtil.parse("<red>Player tidak ditemukan."));
                    return;
                }
                int qty = Math.max(1, Integer.parseInt(args[2]));
                target.getInventory().addItem(itemFactory.createBait(qty));
                sender.sendMessage(TextUtil.parse("<green>Memberikan " + qty + "x umpan ke " + target.getName()));
            }
            case "givecrystal" -> {
                if (args.length < 3) {
                    sender.sendMessage(TextUtil.parse("<red>Gunakan: /jfish givecrystal <player> <jumlah>"));
                    return;
                }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    sender.sendMessage(TextUtil.parse("<red>Player tidak ditemukan."));
                    return;
                }
                int qty = Math.max(1, Integer.parseInt(args[2]));
                target.getInventory().addItem(itemFactory.createUpgradeCrystal(qty));
                sender.sendMessage(TextUtil.parse("<green>Memberikan " + qty + "x " + configManager.getUpgradeItemName() + " ke " + target.getName()));
            }
            case "givefish" -> {
                if (args.length < 3) {
                    sender.sendMessage(TextUtil.parse("<red>Gunakan: /jfish givefish <player> <id_ikan> [jumlah]"));
                    return;
                }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    sender.sendMessage(TextUtil.parse("<red>Player tidak ditemukan."));
                    return;
                }
                FishModels.RareFish fish = configManager.getFishes().get(args[2]);
                if (fish == null) {
                    sender.sendMessage(TextUtil.parse("<red>ID ikan tidak ditemukan di config.yml."));
                    return;
                }
                int qty = args.length >= 4 ? Math.max(1, Integer.parseInt(args[3])) : 1;
                target.getInventory().addItem(itemFactory.createRareFish(fish, qty));
                sender.sendMessage(TextUtil.parse("<green>Memberikan " + qty + "x " + fish.id() + " ke " + target.getName()));
            }
            default -> sender.sendMessage(TextUtil.parse("<red>Sub-command tidak dikenal. Ketik /jfish untuk bantuan."));
        }
    }
}

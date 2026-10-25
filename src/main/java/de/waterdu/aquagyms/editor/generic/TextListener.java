package de.waterdu.aquagyms.editor.generic;

import com.pixelmonmod.pixelmon.api.pokemon.species.Species;
import com.pixelmonmod.pixelmon.api.registries.PixelmonSpecies;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.rewards.RewardCommand;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.pokemon.Team;
import de.waterdu.aquagyms.gym.structures.rules.Allowance;
import de.waterdu.aquagyms.gym.structures.rules.BattleRulesAG;
import de.waterdu.aquagyms.gym.structures.rules.PotionRestriction;
import de.waterdu.aquagyms.gym.structures.rules.SpeciesAG;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.atlantis.file.datatypes.Configuration;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.level.LazyLevel;
import de.waterdu.atlantis.util.text.MessageUtils;
import de.waterdu.atlantis.util.text.Text;
import lombok.SneakyThrows;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class TextListener {

    private final Map<UUID, TextField> map = new HashMap<>();

    public TextListener() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    public void put(PlayerReference player, Class<? extends Configuration> clazz, Field field, Page page) {
        this.map.put(player.uuid(), new TextField(clazz, field, page));
        this.sendMessage(player);
    }

    public void put(PlayerReference player, Object instance, Field field, Page page) {
        this.map.put(player.uuid(), new TextField(instance, field, page));
        this.sendMessage(player);
    }

    public void put(PlayerReference player, Object instance, Page page, RewardCommand rc) {
        this.map.put(player.uuid(), new TextField(instance, page, rc));
        AtlantisUI.open(player, null);
        if(rc.getCommand() == null) {
            MessageUtils.send(Config.format("prefixNeutral").append("First, type the command. Do not use /. @p is the player placeholder:"), player);
        }
    }

    public void put(PlayerReference player, Object instance, Page page) {
        this.map.put(player.uuid(), new TextField(instance, page));
        AtlantisUI.open(player, null);
        MessageUtils.send(Config.format("prefixNeutral").append("Type the username of the new leader:"), player);
    }

    private void sendMessage(PlayerReference player) {
        AtlantisUI.open(player, null);
        MessageUtils.send(Config.format("prefixNeutral").append("Type the new value:"), player);
    }

    @SubscribeEvent
    public void onChat(ServerChatEvent event) {
        if(this.feedText(PlayerReference.get(event.getPlayer()), event.getMessage().getString())) {
            event.setCanceled(true);
        }
    }

    public boolean feedText(PlayerReference player, String message) {
        TextField textField = this.map.remove(player.uuid());
        if(textField != null) {
            textField.apply(player, message);
            return true;
        }
        return false;
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        this.map.remove(event.getEntity().getUUID());
    }

    private static class TextField {

        private final Class<? extends Configuration> clazz;
        private final Object instance;
        private final Field field;

        private final RewardCommand rc;

        private final boolean leader;

        private final Page page;

        public TextField(Class<? extends Configuration> clazz, Field field, Page page) {
            this.clazz = clazz;
            this.instance = null;
            this.field = field;
            this.page = page;
            this.rc = null;
            this.leader = false;
        }

        public TextField(Object instance, Field field, Page page) {
            this.clazz = null;
            this.instance = instance;
            this.field = field;
            this.page = page;
            this.rc = null;
            this.leader = false;
        }

        public TextField(Object instance, Page page, RewardCommand rc) {
            this.clazz = null;
            this.instance = instance;
            this.field = null;
            this.page = page;
            this.rc = rc;
            this.leader = false;
        }

        public TextField(Object instance, Page page) {
            this.clazz = null;
            this.instance = instance;
            this.field = null;
            this.page = page;
            this.rc = null;
            this.leader = true;
        }

        @SneakyThrows
        public void apply(PlayerReference player, String text) {
            if(this.leader) {
                GymData data = (GymData) this.instance;
                Player p = PlayerHelper.getPlayer(text).getNow(null);
                if(p != null) {
                    data.addLeader(p);
                }
                AtlantisUI.open(player, this.page);
                return;
            }
            if(text.charAt(text.length() - 1) == '_') {
                text = text.substring(0, text.length() - 1) + " ";
            }
            if(this.rc != null) {
                if(this.rc.getCommand() == null) {
                    this.rc.setCommand(text);
                    AquaGyms.TEXT_LISTENER.put(player, this.instance, this.page, this.rc);
                    MessageUtils.send(Config.format("prefixNeutral").append("Next, type the message:"), player);
                } else if(this.rc.getMessage() == null) {
                    this.rc.setMessage(Text.of(text));
                    AquaGyms.TEXT_LISTENER.put(player, this.instance, this.page, this.rc);
                    MessageUtils.send(Config.format("prefixNeutral").append("Next, type the description:"), player);
                } else if(this.rc.getDescriptor() == null) {
                    this.rc.setDescriptor(Text.of(text));
                    AquaGyms.TEXT_LISTENER.put(player, this.instance, this.page, this.rc);
                    MessageUtils.send(Config.format("prefixNeutral").append("Next, type whether this reward is repeatable (true/false only):"), player);
                } else if(!this.rc.isRepeatSet()) {
                    this.rc.setRepeat(Boolean.parseBoolean(text));
                    AquaGyms.TEXT_LISTENER.put(player, this.instance, this.page, this.rc);
                    MessageUtils.send(Config.format("prefixNeutral").append("Finally, type the weight (numbers only):"), player);
                } else {
                    this.rc.setWeight(Integer.parseInt(text));
                    List<RewardCommand> list = (List<RewardCommand>) this.instance;
                    list.add(this.rc);
                    AtlantisUI.open(player, this.page);
                }
            } else {
                if (this.field != null) {
                    Object o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);
                    if (o instanceof BattleRulesAG) {
                        if (this.field.getName().equalsIgnoreCase("potionRestrictions")) {
                            List<PotionRestriction> list = (List<PotionRestriction>) this.field.get(o);
                            try {
                                PotionRestriction pr = new PotionRestriction(text);
                                list.add(pr);
                            } catch (Exception ignored) {}
                        } else if (this.field.getName().equalsIgnoreCase("bannedPokemon")) {
                            List<Allowance> list = (List<Allowance>) this.field.get(o);
                            String[] split = text.split(" ");
                            if(StringUtils.isNumeric(split[0])) {
                                int count = Integer.parseInt(split[0]);
                                String heldItem = "";
                                int ability = -1;
                                if(split.length == 3) {
                                    heldItem = split[2];
                                } else if(split.length == 4) {
                                    heldItem = split[2];
                                    if(heldItem.equalsIgnoreCase("-")) {
                                        heldItem = "";
                                    }
                                    if(StringUtils.isNumeric(split[3])) {
                                        ability = Integer.parseInt(split[3]);
                                    }
                                }
                                if(count >= 0) {
                                    String species;
                                    String form;
                                    if(split[1].contains("-")) {
                                        String[] innerSplit = split[1].split("-");
                                        Optional<Species> tester = PixelmonSpecies.fromName(split[1]).getValue();
                                        if(innerSplit.length == 2 && tester.isPresent()) {
                                            species = split[1];
                                            form = "";
                                        } else {
                                            species = innerSplit.length == 2 ? innerSplit[0] : innerSplit[0] + "-" + innerSplit[1];
                                            form = innerSplit.length == 2 ? innerSplit[1] : innerSplit[2];
                                        }
                                    } else {
                                        species = split[1];
                                        form = "";
                                    }
                                    Optional<Species> enumSpecies = PixelmonSpecies.fromName(species).getValue();
                                    if(enumSpecies.isPresent()) {
                                        SpeciesAG s = new SpeciesAG(enumSpecies.get().getName(), ability, form, heldItem);
                                        boolean added = false;
                                        for(Allowance allowance : list) {
                                            if(allowance.getCount() == count) {
                                                allowance.getSpecies().add(s);
                                                added = true;
                                                break;
                                            }
                                        }
                                        if(!added) {
                                            Allowance allowance = new Allowance(count, s);
                                            list.add(allowance);
                                        }
                                    }
                                }
                            }
                        } else {
                            List<String> list = (List<String>) this.field.get(o);
                            list.add(text);
                        }
                    } else {
                        if(this.field.getType().equals(String.class)) {
                            this.field.set(o, text);
                        } else if(this.field.getType().equals(LazyLevel.class)) {
                            this.field.set(o, LazyLevel.of(text));
                        } else {
                            this.field.set(o, Text.of(text));
                        }
                        if (this.clazz != null) {
                            AquaGyms.CONFIG.save(this.clazz);
                            AquaGyms.CONFIG.load(this.clazz);
                        }
                        if (o instanceof Team) {
                            TeamFieldUI page = (TeamFieldUI) this.page;
                            Team team = (Team) o;
                            team.parsePokepaste(!page.addMode);
                        }
                    }
                }
                AtlantisUI.open(player, this.page);
            }
        }
    }
}

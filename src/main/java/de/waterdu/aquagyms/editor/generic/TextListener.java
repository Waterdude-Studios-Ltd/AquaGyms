package de.waterdu.aquagyms.editor.generic;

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
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.impl.common.event.player.ChatEventPayload;
import de.waterdu.atlantis.mod.wrapper.modloader.event.UEvent;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.java.ReflectionUtils;
import de.waterdu.atlantis.util.level.ConfigurableLevel;
import de.waterdu.atlantis.util.text.MessageUtils;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.world.InteractionResult;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TextListener {

    private final Map<UUID, TextField> map = new HashMap<>();

    public TextListener() {
        Mods.modLoader().event(UEvent.CHAT).listen(UEvent.Priority.HIGHEST, this::onChat);
        Mods.modLoader().event(UEvent.LOG_OUT).listen(payload -> {
            this.map.remove(payload.player().getUUID());
            return InteractionResult.PASS;
        });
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
        if (rc.command() == null) {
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

    private InteractionResult onChat(ChatEventPayload payload) {
        return this.feedText(PlayerReference.get(payload.player()), payload.text()) ? InteractionResult.FAIL : InteractionResult.PASS;
    }

    public boolean feedText(PlayerReference player, String message) {
        var textField = this.map.remove(player.uuid());
        if (textField != null) {
            textField.apply(player, message);
            return true;
        }
        return false;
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

        public void apply(PlayerReference player, String text) {
            if (this.leader) {
                var data = (GymData) this.instance;
                var p = PlayerHelper.getPlayer(text).getNow(null);
                if (p != null) {
                    data.addLeader(p);
                }
                AtlantisUI.open(player, this.page);
                return;
            }
            if (text.charAt(text.length() - 1) == '_') {
                text = text.substring(0, text.length() - 1) + " ";
            }
            if (this.rc != null) {
                if (this.rc.command() == null) {
                    this.rc.setCommand(text);
                    AquaGyms.TEXT_LISTENER.put(player, this.instance, this.page, this.rc);
                    MessageUtils.send(Config.format("prefixNeutral").append("Next, type the message:"), player);
                } else if (this.rc.message() == null) {
                    this.rc.setMessage(Text.of(text));
                    AquaGyms.TEXT_LISTENER.put(player, this.instance, this.page, this.rc);
                    MessageUtils.send(Config.format("prefixNeutral").append("Next, type the description:"), player);
                } else if (this.rc.descriptor() == null) {
                    this.rc.setDescriptor(Text.of(text));
                    AquaGyms.TEXT_LISTENER.put(player, this.instance, this.page, this.rc);
                    MessageUtils.send(Config.format("prefixNeutral").append("Next, type whether this reward is repeatable (true/false only):"), player);
                } else if (!this.rc.isRepeatSet()) {
                    this.rc.setRepeat(Boolean.parseBoolean(text));
                    AquaGyms.TEXT_LISTENER.put(player, this.instance, this.page, this.rc);
                    MessageUtils.send(Config.format("prefixNeutral").append("Finally, type the weight (numbers only):"), player);
                } else {
                    this.rc.setWeight(Integer.parseInt(text));
                    var list = (List<RewardCommand>) this.instance;
                    list.add(this.rc);
                    AtlantisUI.open(player, this.page);
                }
            } else {
                if (this.field != null) {
                    var o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);
                    if (o instanceof BattleRulesAG) {
                        if (this.field.getName().equalsIgnoreCase("potionRestrictions")) {
                            var list = (List<PotionRestriction>) ReflectionUtils.read(this.field, o);
                            try {
                                var pr = new PotionRestriction(text);
                                list.add(pr);
                            } catch (Exception ignored) {}
                        } else if (this.field.getName().equalsIgnoreCase("bannedPokemon")) {
                            var list = (List<Allowance>) ReflectionUtils.read(this.field, o);
                            var split = text.split(" ");
                            if (StringUtils.isNumeric(split[0])) {
                                var count = Integer.parseInt(split[0]);
                                var heldItem = "";
                                var ability = "";
                                if (split.length == 3) {
                                    heldItem = split[2];
                                } else if (split.length == 4) {
                                    heldItem = split[2];
                                    if (heldItem.equalsIgnoreCase("-")) {
                                        heldItem = "";
                                    }
                                    ability = split[3].replace('_', ' ');
                                }
                                if (count >= 0) {
                                    String species;
                                    String form;
                                    if (split[1].contains("-")) {
                                        var innerSplit = split[1].split("-");
                                        if (innerSplit.length == 2 && Mods.pokemon().hasSpecies(split[1])) {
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
                                    if (Mods.pokemon().hasSpecies(species)) {
                                        var s = new SpeciesAG(Mods.pokemon().species(species).name(), ability, form, heldItem);
                                        var added = false;
                                        for (var allowance : list) {
                                            if (allowance.count() == count) {
                                                allowance.species().add(s);
                                                added = true;
                                                break;
                                            }
                                        }
                                        if (!added) {
                                            var allowance = new Allowance(count, s);
                                            list.add(allowance);
                                        }
                                    }
                                }
                            }
                        } else {
                            var list = (List<String>) ReflectionUtils.read(this.field, o);
                            list.add(text);
                        }
                    } else {
                        if (this.field.getType().equals(String.class)) {
                            ReflectionUtils.write(this.field, o, text);
                        } else if (this.field.getType().equals(ConfigurableLevel.class)) {
                            ReflectionUtils.write(this.field, o, ConfigurableLevel.of(text));
                        } else {
                            ReflectionUtils.write(this.field, o, Text.of(text));
                        }
                        if (this.clazz != null) {
                            AquaGyms.CONFIG.save(this.clazz);
                            AquaGyms.CONFIG.load(this.clazz);
                        }
                        if (o instanceof Team) {
                            var page = (TeamFieldUI) this.page;
                            var team = (Team) o;
                            team.parsePokepaste(!page.addMode);
                        }
                    }
                }
                AtlantisUI.open(player, this.page);
            }
        }
    }
}

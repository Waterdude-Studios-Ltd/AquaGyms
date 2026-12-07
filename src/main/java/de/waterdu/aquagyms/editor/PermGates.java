package de.waterdu.aquagyms.editor;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.atlantis.file.auto.FileBackedObject;
import de.waterdu.atlantis.file.datatypes.Configuration;
import de.waterdu.atlantis.permission.DynamicPermissions;
import de.waterdu.atlantis.permission.PermissionDefault;
import de.waterdu.atlantis.permission.PermissionRegistry;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@FileBackedObject(mod = AquaGyms.ID, path = "perms.json")
public class PermGates implements Configuration {

    private Map<String, List<Gate>> gates = Maps.newHashMap();

    public PermGates() {
        this.gates.put("StartUI", Lists.newArrayList(
                new Gate(0, 10, "aquagyms.admin.editor.config"),
                new Gate(0, 12, "aquagyms.admin.editor.lang"),
                new Gate(0, 14, "aquagyms.admin.editor.gym"),
                new Gate(0, 16, "aquagyms.admin.editor.elitefour")
        ));
    }

    /**
     * Gives the nodes of the gates in the config to the permission manifest.
     */
    @DynamicPermissions(PermissionDefault.GAMEMASTER)
    static List<String> gateNodes() {
        return AquaGyms.CONFIG.orElse(PermGates.class, new PermGates()).gates.values().stream()
                .flatMap(List::stream)
                .map(Gate::getPerm)
                .distinct()
                .toList();
    }

    public static boolean hasPermission(PlayerReference player, Page instance, int index) {
        return PermGates.hasPermission(player, instance, 0, index);
    }

    public static boolean hasPermission(PlayerReference player, Page instance, int page, int index) {
        List<Gate> gates = AquaGyms.CONFIG.get(PermGates.class).gates.get(instance.getClass().getSimpleName());
        if (gates != null) {
            for (Gate gate : gates) {
                if (gate.page == page && gate.index == index) {
                    return PermissionRegistry.isValid(gate.perm) && player.permission(gate.perm, PermissionDefault.GAMEMASTER);
                }
            }
        }
        return true;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Gate {

        private int page;
        private int index;
        private String perm;
    }
}

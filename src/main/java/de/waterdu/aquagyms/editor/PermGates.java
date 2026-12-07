package de.waterdu.aquagyms.editor;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.atlantis.file.auto.FileBackedObject;
import de.waterdu.atlantis.file.datatypes.Configuration;
import de.waterdu.atlantis.permission.DynamicPermissions;
import de.waterdu.atlantis.permission.PermissionDefault;
import de.waterdu.atlantis.permission.PermissionRegistry;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.util.entity.PlayerReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@FileBackedObject(mod = AquaGyms.ID, path = "perms.json")
public class PermGates implements Configuration {

    private Map<String, List<Gate>> gates = new HashMap<>();

    public PermGates() {
        this.gates.put("StartUI", new ArrayList<>(List.of(
                new Gate(0, 10, "aquagyms.admin.editor.config"),
                new Gate(0, 12, "aquagyms.admin.editor.lang"),
                new Gate(0, 14, "aquagyms.admin.editor.gym"),
                new Gate(0, 16, "aquagyms.admin.editor.elitefour")
        )));
    }

    /**
     * Gives the nodes of the gates in the config to the permission manifest.
     */
    @DynamicPermissions(PermissionDefault.GAMEMASTER)
    static List<String> gateNodes() {
        return AquaGyms.CONFIG.orElse(PermGates.class, new PermGates()).gates.values().stream()
                .flatMap(List::stream)
                .map(Gate::perm)
                .distinct()
                .toList();
    }

    public static boolean hasPermission(PlayerReference player, Page instance, int index) {
        return PermGates.hasPermission(player, instance, 0, index);
    }

    public static boolean hasPermission(PlayerReference player, Page instance, int page, int index) {
        var gates = AquaGyms.CONFIG.get(PermGates.class).gates.get(instance.getClass().getSimpleName());
        if (gates != null) {
            for (var gate : gates) {
                if (gate.page == page && gate.index == index) {
                    return PermissionRegistry.isValid(gate.perm) && player.permission(gate.perm, PermissionDefault.GAMEMASTER);
                }
            }
        }
        return true;
    }

    public static class Gate {

        private int page;
        private int index;
        private String perm;

        public Gate() {}

        public Gate(int page, int index, String perm) {
            this.page = page;
            this.index = index;
            this.perm = perm;
        }

        public String perm() {
            return this.perm;
        }
    }
}

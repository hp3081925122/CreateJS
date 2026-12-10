package com.hp.createjs.kubejs.event;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.latvian.mods.kubejs.event.EventJS;
import dev.latvian.mods.kubejs.generator.DataJsonGenerator;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 土豆加农炮弹药数据包注册事件（server_scripts: CreateEvents.potatoAmmo）：
 * 对齐 CreateRegistries.POTATO_PROJECTILE_TYPE，生成 data/<ns>/create/potato_projectile/type/<path>.json。
 */
public class PotatoAmmoEventJS extends EventJS {
    private final Map<ResourceLocation, PotatoAmmoBuilder> entries = new LinkedHashMap<>();

    public PotatoAmmoBuilder create(ResourceLocation id) {
        PotatoAmmoBuilder builder = new PotatoAmmoBuilder(id);
        entries.put(id, builder);
        return builder;
    }

    public void emitData(DataJsonGenerator generator) {
        for (Map.Entry<ResourceLocation, PotatoAmmoBuilder> entry : entries.entrySet()) {
            ResourceLocation id = entry.getKey();
            ResourceLocation path = new ResourceLocation(
                    id.getNamespace(),
                    "create/potato_projectile/type/" + id.getPath()
            );
            generator.json(path, entry.getValue().toJson());
        }
    }

    public static final class PotatoAmmoBuilder {
        private final ResourceLocation id;
        private final List<String> itemIds = new ArrayList<>();
        private @Nullable String itemTag;
        private int reloadTicks = 10;
        private int damage = 1;
        private int split = 1;
        private float knockback = 1.0F;
        private float drag = 0.99F;
        private float velocityMultiplier = 1.0F;
        private float gravityMultiplier = 1.0F;
        private float soundPitch = 1.0F;
        private boolean sticky = false;
        private @Nullable String dropStackId;
        private int dropStackCount = 1;
        private @Nullable JsonObject renderMode;
        private @Nullable JsonObject preEntityHit;
        private @Nullable JsonObject onEntityHit;
        private @Nullable JsonObject onBlockHit;

        public PotatoAmmoBuilder(ResourceLocation id) {
            this.id = id;
        }

        public PotatoAmmoBuilder items(List<String> items) {
            this.itemTag = null;
            this.itemIds.clear();
            for (String item : items) {
                String trimmed = item.trim();
                if (trimmed.startsWith("#")) {
                    this.itemTag = trimmed;
                    this.itemIds.clear();
                    return this;
                }
                this.itemIds.add(trimmed);
            }
            return this;
        }

        public PotatoAmmoBuilder item(String itemOrTag) {
            String trimmed = itemOrTag.trim();
            if (trimmed.startsWith("#")) {
                this.itemTag = trimmed;
                this.itemIds.clear();
            } else {
                this.itemTag = null;
                this.itemIds.add(trimmed);
            }
            return this;
        }

        public PotatoAmmoBuilder reloadTicks(int ticks) {
            this.reloadTicks = Math.max(1, ticks);
            return this;
        }

        public PotatoAmmoBuilder damage(int damage) {
            this.damage = damage;
            return this;
        }

        public PotatoAmmoBuilder split(int split) {
            this.split = Math.max(1, split);
            return this;
        }

        public PotatoAmmoBuilder knockback(float knockback) {
            this.knockback = knockback;
            return this;
        }

        public PotatoAmmoBuilder drag(float drag) {
            this.drag = drag;
            return this;
        }

        public PotatoAmmoBuilder velocityMultiplier(float velocityMultiplier) {
            this.velocityMultiplier = velocityMultiplier;
            return this;
        }

        public PotatoAmmoBuilder gravityMultiplier(float gravityMultiplier) {
            this.gravityMultiplier = gravityMultiplier;
            return this;
        }

        public PotatoAmmoBuilder soundPitch(float soundPitch) {
            this.soundPitch = soundPitch;
            return this;
        }

        public PotatoAmmoBuilder sticky(boolean sticky) {
            this.sticky = sticky;
            return this;
        }

        public PotatoAmmoBuilder dropStack(String itemId, int count) {
            this.dropStackId = itemId;
            this.dropStackCount = Math.max(1, count);
            return this;
        }

        public PotatoAmmoBuilder renderMode(String mode) {
            String type = mode.contains(":") ? mode : "create:" + mode;
            JsonObject obj = new JsonObject();
            obj.addProperty("type", type);
            if (type.equals("create:toward_motion")) {
                obj.addProperty("sprite_angle_offset", 0);
                obj.addProperty("spin", 0.0F);
            }
            this.renderMode = obj;
            return this;
        }

        public PotatoAmmoBuilder renderModeTowardMotion(int spriteAngleOffset, float spin) {
            JsonObject obj = new JsonObject();
            obj.addProperty("type", "create:toward_motion");
            obj.addProperty("sprite_angle_offset", spriteAngleOffset);
            obj.addProperty("spin", spin);
            this.renderMode = obj;
            return this;
        }

        public PotatoAmmoBuilder preEntityHit(String actionType, @Nullable Map<String, Object> extraFields) {
            this.preEntityHit = buildActionJson(actionType, extraFields);
            return this;
        }

        public PotatoAmmoBuilder onEntityHit(String actionType, @Nullable Map<String, Object> extraFields) {
            this.onEntityHit = buildActionJson(actionType, extraFields);
            return this;
        }

        public PotatoAmmoBuilder onBlockHit(String actionType, @Nullable Map<String, Object> extraFields) {
            this.onBlockHit = buildActionJson(actionType, extraFields);
            return this;
        }

        private static JsonObject buildActionJson(String actionType, @Nullable Map<String, Object> extraFields) {
            JsonObject obj = new JsonObject();
            if (extraFields != null && !extraFields.isEmpty()) {
                for (Map.Entry<String, Object> entry : extraFields.entrySet()) {
                    obj.add(entry.getKey(), toJsonElement(entry.getValue()));
                }
            }
            obj.addProperty("type", actionType.contains(":") ? actionType : "create:" + actionType);
            return obj;
        }

        private static JsonElement toJsonElement(@Nullable Object value) {
            if (value == null) {
                return JsonNull.INSTANCE;
            }
            if (value instanceof JsonElement element) {
                return element;
            }
            if (value instanceof Boolean b) {
                return new JsonPrimitive(b);
            }
            if (value instanceof Number n) {
                return new JsonPrimitive(n);
            }
            if (value instanceof CharSequence cs) {
                return new JsonPrimitive(cs.toString());
            }
            if (value instanceof Map<?, ?> map) {
                JsonObject object = new JsonObject();
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    object.add(String.valueOf(entry.getKey()), toJsonElement(entry.getValue()));
                }
                return object;
            }
            if (value instanceof Iterable<?> iterable) {
                JsonArray array = new JsonArray();
                for (Object item : iterable) {
                    array.add(toJsonElement(item));
                }
                return array;
            }
            return new JsonPrimitive(String.valueOf(value));
        }

        public JsonObject toJson() {
            JsonObject root = new JsonObject();
            if (itemTag != null) {
                root.add("items", new JsonPrimitive(itemTag));
            } else {
                JsonArray arr = new JsonArray();
                for (String item : itemIds) {
                    arr.add(item);
                }
                root.add("items", arr);
            }
            root.addProperty("reload_ticks", reloadTicks);
            root.addProperty("damage", damage);
            root.addProperty("split", split);
            root.addProperty("knockback", knockback);
            root.addProperty("drag", drag);
            root.addProperty("velocity_multiplier", velocityMultiplier);
            root.addProperty("gravity_multiplier", gravityMultiplier);
            root.addProperty("sound_pitch", soundPitch);
            root.addProperty("sticky", sticky);

            if (dropStackId != null && !dropStackId.isEmpty()) {
                // Minecraft 1.20.1 ItemStack.CODEC 使用 id + Count（大写 C）
                JsonObject drop = new JsonObject();
                drop.addProperty("id", dropStackId);
                drop.addProperty("Count", dropStackCount);
                root.add("drop_stack", drop);
            }
            if (renderMode != null) {
                root.add("render_mode", renderMode);
            }
            if (preEntityHit != null) {
                root.add("pre_entity_hit", preEntityHit);
            }
            if (onEntityHit != null) {
                root.add("on_entity_hit", onEntityHit);
            }
            if (onBlockHit != null) {
                root.add("on_block_hit", onBlockHit);
            }
            return root;
        }
    }
}

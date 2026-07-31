package net.bibirclient.util;

import java.util.HashMap;
import java.util.LinkedHashMap;

public class MapBuilder {
    public static class LinkedHashMapBuilder<K, V> {
        LinkedHashMap<K, V> map;
        public LinkedHashMapBuilder() {
            this.map = new LinkedHashMap<K, V>();
        }

        public LinkedHashMapBuilder<K, V> add(K key, V value) {
            map.put(key, value);
            return this;
        }

        public LinkedHashMap<K, V> getMap() {
            return map;
        }
    }

    public static class HashMapBuilder<K, V> {
        HashMap<K, V> map;
        public HashMapBuilder() {
            this.map = new HashMap<K, V>();
        }

        public HashMapBuilder<K, V> add(K key, V value) {
            map.put(key, value);
            return this;
        }

        public HashMap<K, V> getMap() {
            return map;
        }
    }
}

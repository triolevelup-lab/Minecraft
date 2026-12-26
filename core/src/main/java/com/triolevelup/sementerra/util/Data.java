package com.triolevelup.sementerra.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Mapa simples de dados (parecido com NBT) para salvar o mundo, itens especiais e sincronizar máquinas. */
public final class Data {
    public final LinkedHashMap<String, Object> m = new LinkedHashMap<String, Object>();

    public Data put(String k, int v) { m.put(k, v); return this; }
    public Data put(String k, long v) { m.put(k, v); return this; }
    public Data put(String k, float v) { m.put(k, v); return this; }
    public Data put(String k, double v) { m.put(k, v); return this; }
    public Data put(String k, boolean v) { m.put(k, v ? 1 : 0); return this; }
    public Data put(String k, String v) { m.put(k, v == null ? "" : v); return this; }
    public Data put(String k, byte[] v) { m.put(k, v); return this; }
    public Data put(String k, Data v) { m.put(k, v); return this; }
    public Data put(String k, List<Data> v) { m.put(k, v); return this; }

    public boolean has(String k) { return m.containsKey(k); }
    public void remove(String k) { m.remove(k); }
    private Number num(String k) { Object o = m.get(k); return o instanceof Number ? (Number) o : null; }
    public int i(String k) { return i(k, 0); }
    public int i(String k, int d) { Number n = num(k); return n == null ? d : n.intValue(); }
    public long l(String k) { return l(k, 0); }
    public long l(String k, long d) { Number n = num(k); return n == null ? d : n.longValue(); }
    public float f(String k) { return f(k, 0); }
    public float f(String k, float d) { Number n = num(k); return n == null ? d : n.floatValue(); }
    public double d(String k, double d) { Number n = num(k); return n == null ? d : n.doubleValue(); }
    public boolean b(String k) { return i(k, 0) != 0; }
    public String s(String k) { return s(k, ""); }
    public String s(String k, String d) { Object o = m.get(k); return o instanceof String ? (String) o : d; }
    public byte[] bytes(String k) { Object o = m.get(k); return o instanceof byte[] ? (byte[]) o : null; }
    public Data put(String k, int[] v) { StringBuilder b = new StringBuilder(); for (int i = 0; i < v.length; i++) b.append(i > 0 ? "," : "").append(v[i]); m.put(k, b.toString()); return this; }
    public int[] ints(String k) { String t = s(k); if (t.isEmpty()) return null; String[] q = t.split(","); int[] r = new int[q.length]; try { for (int i = 0; i < r.length; i++) r[i] = Integer.parseInt(q[i]); } catch (NumberFormatException e) { return null; } return r; }
    public Data data(String k) { Object o = m.get(k); return o instanceof Data ? (Data) o : null; }
    @SuppressWarnings("unchecked")
    public List<Data> list(String k) { Object o = m.get(k); return o instanceof List ? (List<Data>) o : new ArrayList<Data>(); }

    public void write(Buf b) {
        b.vi(m.size());
        for (Map.Entry<String, Object> e : m.entrySet()) {
            Object v = e.getValue();
            b.str(e.getKey());
            if (v instanceof Integer) b.b(1).i((Integer) v);
            else if (v instanceof Long) b.b(2).l((Long) v);
            else if (v instanceof Float) b.b(3).f((Float) v);
            else if (v instanceof Double) b.b(4).d((Double) v);
            else if (v instanceof String) b.b(5).str((String) v);
            else if (v instanceof byte[]) b.b(6).blob((byte[]) v);
            else if (v instanceof Data) { b.b(7); ((Data) v).write(b); }
            else if (v instanceof List) {
                List<?> l = (List<?>) v;
                b.b(8).vi(l.size());
                for (Object o : l) ((Data) o).write(b);
            } else b.b(0);
        }
    }

    public static Data read(Buf b) {
        Data d = new Data();
        int n = b.vi();
        for (int k = 0; k < n; k++) {
            String c = b.str();
            switch (b.b()) {
                case 1: d.m.put(c, b.i()); break;
                case 2: d.m.put(c, b.l()); break;
                case 3: d.m.put(c, b.f()); break;
                case 4: d.m.put(c, b.d()); break;
                case 5: d.m.put(c, b.str()); break;
                case 6: d.m.put(c, b.blob()); break;
                case 7: d.m.put(c, read(b)); break;
                case 8: {
                    int q = b.vi();
                    List<Data> l = new ArrayList<Data>(q);
                    for (int i = 0; i < q; i++) l.add(read(b));
                    d.m.put(c, l);
                    break;
                }
                default: break;
            }
        }
        return d;
    }

    public Data copy() { Buf b = new Buf(); write(b); return read(b); }

    @Override public boolean equals(Object o) {
        if (!(o instanceof Data)) return false;
        Buf a = new Buf(), b = new Buf();
        write(a); ((Data) o).write(b);
        return java.util.Arrays.equals(a.array(), b.array());
    }
    @Override public int hashCode() { return m.keySet().hashCode(); }
    @Override public String toString() { return m.toString(); }
}

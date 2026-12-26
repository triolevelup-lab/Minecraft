package com.triolevelup.sementerra.server;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Fx;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Tool;
import com.triolevelup.sementerra.util.Mth;

/** Golpes corpo a corpo do jogador: recarga, críticos, varredura, encantamentos e efeitos das armas. */
final class Combate {
    private Combate() {}

    static void golpe(ServerPlayer p, Entity e) {
        WorldS w = p.ws(); float carga = p.carga(); p.recarga = 0; ItemStack st = p.naMao(); float d = st == null ? 1 : Math.max(1, st.item.dano(st)); Living alvo = e instanceof Living ? (Living) e : null;
        if (e instanceof Player && (!w.s.pvp || ((Player) e).modo != Player.SOBREVIVENCIA)) return;
        if (st != null) { int a = st.enc("afiacao"); if (a > 0) d += 0.5f + a * 0.5f; a = st.enc("exorcismo"); if (a > 0 && alvo instanceof Mob && ((Mob) alvo).esp.mortoVivo) d += a * 2.5f; }
        if (p.tem(Fx.FORCA)) d += 3 * p.nivel(Fx.FORCA); if (p.tem(Fx.FRAQUEZA)) d = Math.max(0.5f, d - 4 * p.nivel(Fx.FRAQUEZA)); d *= carga;
        boolean crit = p.queda > 0.08 && !p.noChao && !p.naAgua && p.montaria == null && carga > 0.9f && !p.voando && alvo != null; if (crit) d *= 1.5f; boolean corria = p.correndo && carga > 0.9f;
        if (!e.ferir(d, p, "jogador")) { w.som(Som.CLIQUE, e.x, e.y + e.alt / 2, e.z, 0.4f, 0.6f); return; }
        p.cansar(0.1f); if (e instanceof Mob) p.registrar((Mob) e);
        float emp = (st == null ? 0 : st.item.empurrao + st.enc("repulsao") * 0.45f) + (corria ? 0.45f : 0); if (alvo != null && emp > 0) { alvo.empurrar(p.x == e.x ? Mth.sin(p.yaw * Mth.RAD) * -1 : e.x - p.x, e.z - p.z, 0.25f + emp); w.velocidadeMudou(e); }
        w.som(crit ? Som.CRITICO : Som.ESPADA, e.x, e.y + e.alt / 2, e.z, 0.8f, 0.9f + w.rng.nextFloat() * 0.2f); if (crit) w.fx(Fxs.CRITICO, e.x, e.y + e.alt * 0.6, e.z, 12, 0.4f, 0.2f, 0); w.fx(Fxs.NUMERO, e.x, e.y + e.alt + 0.2, e.z, 1, 0.3f, 0.05f, Math.round(d * 10) | (crit ? 1 << 30 : 0));
        if (st == null) return; int f = st.enc("aspecto_fogo"); if (f > 0) e.fogo = Math.max(e.fogo, f * 80);
        if (alvo != null) {
            if (st.item.efeito != null && carga > 0.6f) st.item.efeito.acerta(w, alvo, p, st, d); int v = st.enc("vampirismo"); if (v > 0 || p.tem(Fx.VAMPIRO)) p.curar(d * 0.06f * (v + 2 * p.nivel(Fx.VAMPIRO))); int r = st.enc("relampago"); if (r > 0 && w.rng.chance(0.08f * r)) w.relampago(e.x, e.y, e.z, false);
            if (st.item.ferramenta == Tool.ESPADA && carga > 0.9f && !corria && p.noChao) { float q = 1 + d * (0.2f + 0.2f * st.enc("varredura")); boolean houve = false; for (Entity o : w.perto(e.x, e.y, e.z, 1.8 + st.item.alcance * 0.4, e)) if (o != p && o instanceof Living && !(o instanceof Player && !w.s.pvp) && !(o instanceof Mob && (((Mob) o).manso || ((Mob) o).indole == Species.NPC || ((Mob) o).indole == Species.PACIFICO)) && p.dist2(o) < 20) { ((Living) o).empurrar(o.x - p.x, o.z - p.z, 0.3f); o.ferir(q, p, "jogador"); houve = true; } if (houve) w.fx(Fxs.ONDA, p.x + Mth.sin(p.yaw * Mth.RAD) * 1.4, p.y + 1, p.z - Mth.cos(p.yaw * Mth.RAD) * 1.4, 1, 1.4f, 0, 0xFFFFFF); }
        }
        p.desgastar(st, st.item.ferramenta == Tool.ESPADA || st.item.ferramenta == 0 ? 1 : 2);
    }
}

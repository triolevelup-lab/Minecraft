package com.triolevelup.sementerra.model;

import static com.triolevelup.sementerra.model.Modelo.*;

import com.triolevelup.sementerra.util.Mth;

/** Dá movimento aos ossos: andar, nadar, voar, respirar, piscar, atacar, conjurar, sentar… Cada espécie e cada indivíduo têm ritmo próprio. */
public final class Anima {
    private Anima() {}

    /** Situação da criatura neste quadro. */
    public static final class Ficha {
        /** Segundos, fase e amplitude dos passos, cabeça relativa ao corpo (graus), golpe 0..1 (0 = parado). */
        public float t, fase, amp, cabYaw, cabPitch, golpe, golpeEsq, vy, vel, inflar, aberto;
        /** Estado especial e segundos nele; número próprio do indivíduo e da espécie (0..1). */
        public int est; public float estT, ind, esp;
        public boolean noChao = true, nadando, voando, sentado, montado, agachado, dormindo, planando, raivoso, pasta, dir, esq, arco, bloqueia, comendo, hostil, morto, bebe; public float arcoF;
        public void limpar() { golpe = golpeEsq = vy = vel = inflar = aberto = arcoF = 0; est = 0; estT = 0; noChao = true; nadando = voando = sentado = montado = agachado = dormindo = planando = raivoso = pasta = dir = esq = arco = bloqueia = comendo = hostil = morto = bebe = false; }
    }

    private static float s(float a) { return Mth.sin(a); }
    private static float c(float a) { return Mth.cos(a); }
    /** Pulso raro: 0 quase sempre, sobe a 1 por instantes (orelhas, piscadas). */
    private static float pulso(float t, float per, float dur, float d) { float q = Mth.frac(t / per + d) * per; return q < dur ? s(q / dur * Mth.PI) : 0; }

    public static void pose(Modelo m, Ficha f) {
        m.zerar(); Corpo co = m.corpo; int pl = co.plano; float t = f.t, i0 = f.ind * 17, e = f.esp, amp = Math.min(1, f.amp), pc = Math.max(1.5f, m.medPerna), freq = 0.6662f * Mth.clamp((float) Math.sqrt(12 / (pc * Math.max(0.4f, co.escala))), 0.55f, 1.9f), w = f.fase * freq * (0.94f + e * 0.12f), passo = Mth.clamp(300 / (pc + 4), 14, 42) * amp;
        float at = f.golpe > 0 ? s((float) Math.sqrt(f.golpe) * Mth.PI) : 0, resp = s(t * (1.7f + e) + i0), prep = f.est == 1 ? Math.min(1, f.estT * 3) : 0, bote = f.est == 2 ? Math.min(1, f.estT * 5) : 0, magia = f.est == 3 ? Math.min(1, f.estT * 4) : 0, esc = f.est == 4 ? Math.min(1, f.estT * 4) : 0, morde = Math.max(at, Math.max(bote * 0.7f, magia * 0.5f)), treme = prep * s(t * 42) * 1.2f;
        boolean longe = pl == Corpo.QUAD || pl == Corpo.DRAGAO, salta = pl == Corpo.QUAD && (co.orelha == 3 && pc < 5), ar = f.voando && !f.noChao; float pisca = pulso(t, 3.2f + e * 2, 0.16f, f.ind) > 0.2f || f.dormindo ? 1 : 0, galope = longe && amp > 0.75f ? (amp - 0.75f) * 4 : 0;
        float pasto = f.pasta && amp < 0.06f && !f.sentado ? Mth.smooth(0.35f, 0.62f, s(t * (0.21f + e * 0.1f) + i0 * 3)) : 0;
        for (Osso o : m.ossos) {
            float l = o.lado; switch (o.papel) {
                case RAIZ: if (treme != 0) o.ox += treme * 0.35f; if (pl == Corpo.GOSMA) { float k = f.noChao ? prep > 0 ? 0.72f : 1 + resp * 0.03f : Mth.clamp(1 + f.vy * 0.9f, 0.8f, 1.35f); if (f.inflar != 0) k *= 1 + f.inflar; o.sy = k; o.sx = o.sz = 1 / (float) Math.sqrt(k); } else if (f.inflar > 0) { float k = 1 + f.inflar * 0.25f + s(t * 60) * f.inflar * 0.04f; o.sx = o.sz = k; o.sy = 1 + f.inflar * 0.08f; } break;
                case CORPO: corpo(m, o, f, pl, t, i0, e, amp, w, resp, prep, bote, esc, at, salta, galope, pc, ar); break;
                case PEITO: { float k = 0; o.sx = o.sz = 1 + resp * 0.008f; if (f.agachado) { o.ax -= 26; } if (at > 0) { float q = s((float) Math.sqrt(f.golpe) * Mth.TAU); o.ay += q * 12; } if (magia > 0) o.ax += 8 * magia; if (pl == Corpo.HUMANO && f.hostil && co.bracos == 1) o.ax -= 5 + s(w) * amp * 3; o.az += c(w) * amp * 2.2f; break; }
                case PESCOCO: { if (o.seg == 1) { o.ay = -f.cabYaw * 0.12f + s(t * 0.9f + o.i * 0.7f) * 3; o.ax = -f.cabPitch * 0.1f + s(t * 1.1f + o.i * 0.6f) * 3 + (o.i < 2 ? -bote * 10 : bote * 6) + magia * (o.i < 2 ? 8 : -5); break; } float des = pasto * Math.min(80, o.rx + 38); o.ax = -des + (longe ? s(w * 2 + 0.6f) * amp * 4 : c(w * 2) * amp * 9) - morde * 14 + prep * 8; o.ay = -f.cabYaw * 0.3f; if (pl == Corpo.AVE) { o.oz = c(w * 2) * amp * co.nc * 0.16f; o.ax += pulso(t, 5 + e * 3, 0.9f, f.ind) * -50 * (amp < 0.1f && f.pasta ? 1 : 0); } break; }
                case CABECA: cabeca(m, o, f, pl, t, i0, e, amp, w, at, morde, prep, magia, esc, pasto, longe); break;
                case MAXILAR: { float ab = morde * 34 + magia * 22 + prep * 10 + f.aberto * 28; if (pasto > 0.8f) ab += (s(t * 9) + 1) * 5; if (pl == Corpo.HUMANO) { o.sy = 1 + ab * 0.08f; break; } if (pl == Corpo.GOLEM) { o.sy = 1 + ab * 0.02f; break; } if (co.boca == 4 && f.raivoso) ab += 10 + s(t * 5) * 5; o.ax = -ab - (co.pad == Corpo.OSSO ? Math.abs(s(t * 7 + i0)) * amp * 8 : 0); break; }
                case PERNA: perna(m, o, f, pl, t, i0, amp, w, passo, salta, galope, pc, ar, esc); break;
                case CANELA: if (o.seg == 9) { float g = fasePerna(pl, o.i, l, false, 0); o.az = l * Math.max(0, s(w + g)) * amp * -14; if (ar) o.az = l * -28; break; } { float g = w + fasePerna(pl, o.i, l, salta, galope), fl = Math.max(0, s(g + 0.5f)) * amp; if (pl == Corpo.HUMANO || pl == Corpo.BIPE || pl == Corpo.GOLEM) { o.ax = -fl * 62; if (f.montado || f.sentado) o.ax = -74; if (f.agachado) o.ax -= 34; if (!f.noChao && !f.voando && !f.nadando && !f.montado) o.ax -= 22; if (f.nadando || f.planando) o.ax = -8 - s(t * 7 + l * 1.5f) * 8; } else { o.ax = -fl * 52 - (o.seg == 1 ? 6 : 0); if (f.sentado) o.ax = o.seg == 1 ? -118 : 0; if (ar) o.ax = -42; } } break;
                case BRACO: braco(m, o, f, pl, t, i0, amp, w, at, prep, magia, bote, pc, ar); break;
                case ANTEBRACO: { float k = 12 + Math.max(0, s(w + (l > 0 ? 0 : Mth.PI))) * amp * 34; if (co.bracos == 1 && f.hostil) k = 6 + resp * 3; if (l > 0 && f.dir) k += 14; if (l < 0 && f.esq) k += 14; if (at > 0 && l > 0) k *= 1 - at * 0.8f; if (f.arco) k = l > 0 ? 10 + 74 * f.arcoF : 4; if (f.comendo && l > 0) k = 88; if (f.bloqueia && l < 0) k = 78; if (magia > 0) k = 24 + s(t * 9 + l) * 10; if (f.nadando || f.planando) k = 8; if (f.agachado) k += 8; o.ax = k; break; }
                case PINCA: { float k = pulso(t, 2.4f + e, 0.5f, f.ind + l * 0.25f); o.az = l * (k * 14 + at * 24); break; }
                case MANDIBULA: { float k = 9 + s(t * (pl == Corpo.INSETO ? 5 : 2) + i0 + l) * 5 + morde * 34; if (o.i == 1) o.az = -l * (8 + pulso(t, 1.9f + e, 0.35f, f.ind + l * 0.2f) * 26 + morde * 20); else o.ay = -l * k; break; }
                case CAUDA: cauda(o, f, co, pl, t, i0, e, amp, w, prep, morde); break;
                case SEGMENTO: segmento(m, o, f, co, pl, t, i0, amp, w, prep, bote); break;
                case LEME: { float v = 2.6f + f.vel * 9, a = 20 + Math.min(16, f.vel * 60), q = t * v - 1.9f + i0; if (o.lado == 1) o.ax = s(q * 0.6f) * a * 0.9f; else o.ay = s(q) * a * 1.15f; break; }
                case BARBATANA: { if (o.i == 5) { o.az = s(t * 1.7f + i0) * 3; break; } if (pl == Corpo.QUAD) { float g = w + (o.i == 0 ? 0 : Mth.PI) + (l > 0 ? 0 : Mth.PI * 0.5f); if (f.nadando || f.voando) { o.az = l * s(t * 3.4f + o.i) * 30; o.ay = l * c(t * 3.4f + o.i) * 14; } else o.ay = s(g) * amp * 26; break; } if (o.seg == 1) { o.az = l * s(t * (1.9f + f.vel * 7) - o.i * 0.8f + i0) * (o.i == 0 ? 24 : 28); break; } o.az = l * s(t * 2.2f + i0) * 12; o.ay = l * (s(t * 1.6f + i0) * 9 - Math.min(24, f.vel * 80)); break; }
                case TENTACULO: { float v = pl == Corpo.FLUTUA ? 1.9f : 2.3f, a = pl == Corpo.FLUTUA ? 9 : 10 + o.seg * 5; float g = o.i * Mth.TAU / 8; if (pl == Corpo.POLVO) { float p = s(t * v * (1 + f.vel * 3) - o.seg * 0.8f + i0); float rx = c(g + 0.4f), rz = s(g + 0.4f); o.ax = -rx * p * a * 0.8f + s(t * 1.1f + o.i) * 5; o.az = rz * p * a * 0.8f + c(t * 1.3f + o.i * 2) * 5; if (at > 0 && o.i % 3 == 0) o.ax += at * 50; } else { o.ax = s(t * v + o.i * 0.9f - o.seg + i0) * a - Math.min(34, f.vel * 90); o.az = c(t * v * 0.7f + o.i * 1.7f) * a * 0.5f; } break; }
                case ASA: asa(o, f, co, pl, t, i0, e, ar, w, amp, morde); break;
                case ASA2: asa2(o, f, co, pl, t, i0, e, ar); break;
                case ORELHA: { float k = pulso(t, 3.7f + e * 2, 0.3f, f.ind + l * 0.17f); if (co.orelha == 5) { o.ay = l * (-10 + s(t * 1.3f + i0) * 13 - prep * 30); break; } if (co.orelha == 3) { o.ax = -amp * 34 - k * 16 + (f.raivoso ? -40 : 0); o.az = -l * k * 12; break; } o.az = -l * (k * 20 + (f.raivoso ? 14 : 0)); o.ax = -amp * 8; if (pl == Corpo.BIPE && co.kl <= 0) o.az += s(t * 3 + o.y) * 9; if (pl == Corpo.HUMANO) { o.az = -l * (2 + amp * 8 * Math.abs(s(w))); o.ax = -amp * 14; } if (co.bracos == -4) { o.az = 0; o.ax = s(t * 1.2f + o.ry) * 4; } break; }
                case ANTENA: o.ax = s(t * 2.6f + i0 + l) * 9 - Math.min(26, f.vel * 90); o.az = l * c(t * 1.9f + i0) * 7; break;
                case TROMBA: { float q = t * 1.2f + i0 - o.i * 0.7f; o.ay = s(q) * 5; o.ax = s(q * 0.8f) * 5 + (o.i == 0 ? pasto * 14 : 0) + at * (o.i == 0 ? 70 : 12) + pulso(t, 9 + e * 4, 2.2f, f.ind) * (o.i == 0 ? 26 : 15) - pasto * 3; break; }
                case CAPA: if (o.i == 0) o.ax = -8 - Math.min(58, f.vel * 260) - s(t * 3) * 3 * (0.4f + amp); break;
                case CHAMA: { float q = t * 9 + o.i * 1.9f + i0; o.sy = 1 + s(q) * 0.20f + s(q * 1.7f) * 0.10f; o.sx = 1 - s(q) * 0.08f; o.az = s(q * 0.7f) * 8; o.ax = -Math.min(44, f.vel * 150) + s(q * 0.5f) * 6; break; }
                case GIRA: if (pl == Corpo.REDEMOINHO) { o.ay = t * (420 - o.i * 34) % 360; float q = t * 2.3f - o.i * 0.5f; o.ox = s(q) * (0.4f + o.i * 0.35f); o.oz = c(q) * (0.4f + o.i * 0.35f); } else o.az = t * (60 + amp * 260) % 360; break;
                case ORBITA: { float v = pl == Corpo.REDEMOINHO ? 220 : o.lado == 1 ? -110 : 110; o.ay = (t * v * (1 + magia + prep) + o.i * (pl == Corpo.REDEMOINHO ? 131 : 90) + o.lado * 45) % 360; o.oy = s(t * 2.4f + o.i * 1.3f) * co.ca * (pl == Corpo.REDEMOINHO ? 0.05f : 0.10f); break; }
                case PALPEBRA: if (o.i == 1) { o.oy = 0; o.ax = l * (12 - pisca * 40 + (f.raivoso ? -8 : 0) - morde * 6); } else { o.sy = pisca; o.some = pisca < 0.1f; } break;
                case TAMPA: { float k = o.seg == 1 ? Math.max(morde * 52, prep * 16 + pulso(t, 2.2f, 0.4f, f.ind) * (f.hostil && f.raivoso ? 26 : 0) + Math.abs(s(w)) * amp * 20) : o.seg == 2 ? 14 + resp * 6 + morde * 40 + pulso(t, 3 + e, 0.35f, f.ind) * 26 : 0; if (o.seg == 0) { o.oy = Math.max(morde, Math.max(magia, prep * 0.6f)) * co.ka * 1.1f + (f.raivoso ? co.ka * 0.4f : pulso(t, 6, 1.6f, f.ind) * co.ka * 0.25f); o.ay = o.oy * 24; } else o.ax = k; break; }
                case ABDOME: o.sy = o.sx = 1 + s(t * 2.8f + i0) * 0.025f; o.ax = s(w * 2) * amp * 3 - at * 14; break;
                default:
            }
        }
    }

    private static void corpo(Modelo m, Osso o, Anima.Ficha f, int pl, float t, float i0, float e, float amp, float w, float resp, float prep, float bote, float esc, float at, boolean salta, float galope, float pc, boolean ar) {
        Corpo co = m.corpo; float ondas = Math.abs(s(w)) * amp; switch (pl) {
            case Corpo.QUAD: o.sy = 1 + resp * 0.012f; o.sx = 1 + resp * 0.008f; o.oy = ondas * Math.min(1.4f, pc * 0.08f) - prep * pc * 0.22f - esc * pc * 0.9f; o.ax = c(w) * amp * 1.5f + galope * s(w) * 7 + (salta ? s(w) * amp * 15 : 0); if (salta) o.oy += Math.max(0, s(w + 0.6f)) * amp * 3.4f; o.az = s(w) * amp * 1.6f; if (f.sentado) { o.ax = Math.min(34, 12 + pc * 2); o.oy = -pc * 0.38f; } if (bote > 0) { o.oz -= bote * 1.4f; o.ax -= bote * 5; } if (at > 0) o.oz -= at * co.cc * 0.12f; if (f.nadando) o.ax += 6; if (ar) { o.oy += s(t * 7) * 0.6f; } break;
            case Corpo.DRAGAO: o.sy = 1 + resp * 0.012f; o.oy = ondas * 0.7f + (ar ? s(t * 3.1f + 2.6f) * 2.2f : 0); o.ax = c(w) * amp * 1.5f + (ar ? Mth.clamp(f.vy * 60, -24, 24) : 0); o.az = s(w) * amp * 2; break;
            case Corpo.BIPE: case Corpo.GOLEM: o.sy = 1 + resp * 0.010f; o.oy = ondas * Math.min(1.2f, pc * 0.09f) - prep * pc * 0.12f; o.az = (co.boca == 1 && pl == Corpo.BIPE ? 9 : pl == Corpo.GOLEM ? 3.4f : 2.4f) * s(w) * amp; o.ay = c(w) * amp * 4; o.ax = -(co.boca == 2 || co.boca == 4 ? 7 : 2) * amp - bote * 14 - at * 9; if (co.kl <= 0) o.az += s(t * 1.4f + i0) * 1.5f; if (f.sentado || f.montado) o.oy = -pc * 0.75f; if (ar) { o.oy += s(t * 5) * 0.7f; o.ax -= 12; } if (co.cauda == 6 && pl == Corpo.BIPE) o.ax -= 5; break;
            case Corpo.HUMANO: o.oy = ondas * 0.55f; if (f.agachado) { o.oy -= 2.2f; o.oz += 2.6f; } if (f.sentado && !f.montado) o.oy -= 10; break;
            case Corpo.AVE: o.oy = ondas * 0.35f + resp * 0.08f; if (ar) { o.ax = Mth.clamp(f.vy * 90, -38, 40) - o.rx * 0.75f; o.oy += s(t * 11) * 0.4f; } else { o.ax = s(w * 2) * amp * 3; o.az = s(w) * amp * 4; } if (f.sentado) o.oy -= pc * 0.8f; break;
            case Corpo.PEIXE: { float v = 2.6f + f.vel * 9, q = t * v + i0; boolean hor = m.acha(SEGMENTO, 1) != null; if (hor) o.ax = s(q * 0.6f) * 4 + Mth.clamp(f.vy * 80, -40, 40); else { o.ay = s(q) * -7; o.ax = Mth.clamp(f.vy * 90, -46, 46); } if (!f.nadando && f.noChao) { o.az = 82 + s(t * 14 + i0) * 12; o.oy = -co.ca * 0.3f + Math.abs(s(t * 7)) * 2; } break; }
            case Corpo.COBRA: { float q = t * 1.3f + i0; o.ay = s(w * 0.9f + 0.6f) * (12 * amp + 2); if (ar || f.voando) { o.oy = s(t * 1.7f + i0) * co.ca * 0.3f; o.ax = Mth.clamp(f.vy * 60, -30, 30); } break; }
            case Corpo.INSETO: if (ar || f.voando) { o.oy = s(t * 3.2f + i0) * 0.9f; o.ax = -Math.min(18, f.vel * 80); o.az = s(t * 2.1f + i0) * 3; } else { o.oy = Math.abs(s(w * 2)) * amp * 0.5f + resp * 0.2f - prep * pc * 0.2f; o.ay = s(w) * amp * 3; o.ax = bote * 16 + prep * 7; } break;
            case Corpo.FLUTUA: o.oy = s(t * 1.8f + i0) * 1.6f; o.ax = -Math.min(24, f.vel * 90) - bote * 16; o.az = s(t * 1.1f + i0) * 3; if (co.pad == Corpo.CHAMAS && co.plano == Corpo.FLUTUA) o.ax = 0; break;
            case Corpo.POLVO: { float v = 2.3f * (1 + f.vel * 3), q = s(t * v + i0 + 0.6f); o.sx = o.sz = 1 + q * 0.055f; o.sy = 1 - q * 0.06f; o.oy = -q * co.ca * 0.06f; if (f.nadando && co.cl < 20) o.ax = -Math.min(58, f.vel * 260); if (co.cl >= 20) o.oy += s(t * 0.9f + i0) * 3; break; }
            case Corpo.MORCEGO: o.oy = s(t * 17) * 0.8f; o.ax = -Math.min(24, f.vel * 80); break;
            case Corpo.RASTEIRO: o.ay = c(w) * amp * 9; o.oy = -prep + resp * 0.06f; o.sy = 1 + resp * 0.012f; if (f.nadando) o.ay += s(t * 3) * 8; if (pc < 1) { o.ay *= 0.2f; o.sz = 1 + s(t * 3 + i0) * 0.05f * Math.min(1, amp * 5); } if (bote > 0) o.oz = -bote * 2; break;
            case Corpo.OLHO: o.oy = s(t * 1.6f + i0) * 1.4f; break;
            case Corpo.REDEMOINHO: o.ax = -Math.min(16, f.vel * 60); break;
            default:
        }
    }

    private static void cabeca(Modelo m, Osso o, Ficha f, int pl, float t, float i0, float e, float amp, float w, float at, float morde, float prep, float magia, float esc, float pasto, boolean longe) {
        Corpo co = m.corpo; if (o.seg == 2 && pl != Corpo.OLHO) { if (pl == Corpo.REDEMOINHO) { o.ay = -f.cabYaw; o.oy = s(t * 2) * 0.6f; } return; } float cur = amp < 0.05f && !f.raivoso ? s(t * (0.43f + e * 0.2f) + i0) : 0; o.ay = -f.cabYaw * (longe && co.nc > 0 ? 0.7f : 1) + (cur > 0.6f ? (cur - 0.6f) * 40 * (f.ind > 0.5f ? 1 : -1) : 0); o.ax = -f.cabPitch * (pl == Corpo.PEIXE ? 0.3f : 1);
        if (pasto > 0 && co.nc > 0) o.ax += pasto * 14 + (pasto > 0.8f ? s(t * 9) * 3 : 0); else if (pasto > 0) { o.ax -= pasto * 30; o.oy -= pasto * co.ka * 0.3f; if (pasto > 0.8f) o.ax += s(t * 9) * 3; }
        if (longe) { o.ax += -s(w * 2) * amp * 3 + morde * 10; o.oz -= morde * 1.2f; if (co.chifre == 1 || co.chifre == 2 && co.boca != 8 || co.chifre == 4) o.ax -= prep * 34 + (f.est == 2 ? 30 : 0); } else if (pl == Corpo.AVE) { o.ax -= c(w * 2) * amp * 8; o.az = pulso(t, 4 + e * 2, 0.8f, f.ind + 0.4f) * 22; if (morde > 0) { o.ax -= morde * 28; o.oz -= morde * 1.6f; } } else if (pl == Corpo.HUMANO) { if (f.hostil && co.bracos == 1) o.az = s(t * 1.7f + i0) * 5; if (f.nadando || f.planando) o.ax += 62; if (f.agachado) o.ax += 26; o.ax += magia * 14; if (f.comendo) o.ax += s(t * 22) * 4 - 6; } else { o.ax -= morde * 8; o.az = s(t * 0.9f + i0) * 1.4f; if (pl == Corpo.BIPE || pl == Corpo.GOLEM) o.ax += (co.boca == 2 || co.boca == 4 ? 6 : 1) * amp; }
        if (f.raivoso && longe) o.ax -= 5; if (esc > 0) { o.oz += esc * co.kc * 0.8f; o.ax -= esc * 30; } if (f.bebe && pl != Corpo.PEIXE && pl != Corpo.COBRA) { o.sx = o.sy = o.sz = 1.42f; } if (f.dormindo) { o.ax = longe ? -26 : 0; o.ay = 0; }
        if (pl == Corpo.COBRA) { o.ay = -f.cabYaw * 0.7f - s(w * 0.9f + 0.6f) * 12 * amp; o.oz = -morde * co.kc * 0.5f; }
    }

    /** Fase de cada perna: passo cruzado, trote, galope ou pulo. */
    private static float fasePerna(int pl, int i, float l, boolean salta, float galope) {
        if (pl == Corpo.INSETO) return (i & 1) * Mth.PI + (l > 0 ? 0 : Mth.PI) + i * 0.35f; if (salta) return i == 0 ? 0.4f : Mth.PI * 0.9f; float d = (i & 1) * Mth.PI + (l > 0 ? 0 : Mth.PI); if (galope > 0 && pl == Corpo.QUAD) { float g = (i == 0 ? 0 : 2.4f) + (l > 0 ? 0 : 0.7f); float q = d % Mth.TAU; return q + (g - q) * Math.min(1, galope); } return d;
    }
    private static void perna(Modelo m, Osso o, Ficha f, int pl, float t, float i0, float amp, float w, float passo, boolean salta, float galope, float pc, boolean ar, float esc) {
        float l = o.lado, g = w + fasePerna(pl, o.i, l, salta, galope); Corpo co = m.corpo; if (pl == Corpo.INSETO) { if (ar || f.voando) { o.ay = s(t * 2 + o.i) * 5; o.az = l * s(t * 2.4f + o.i) * 5; return; } o.ay = c(g) * amp * 26 * l; o.az = l * Math.max(0, s(g)) * amp * 20 + l * f.est * 0; if (o.i == 0 && f.est == 1) o.az += l * 34; return; }
        if (o.seg == 7) { o.ay = l * c(g) * amp * 34; o.az = l * Math.max(0, s(g)) * amp * 24; if (f.nadando) { o.ay = -l * 46 + s(t * 3 + o.i) * 8; } return; }
        o.ax = c(g) * passo; if (pl == Corpo.HUMANO || pl == Corpo.BIPE || pl == Corpo.GOLEM) { if (f.montado) { o.ax = 78; o.ay = -l * 18; return; } if (f.sentado) { o.ax = 86; o.ay = -l * 9; o.oy = pl == Corpo.HUMANO ? -10 : -pc * 0.75f; return; } if (f.agachado) { o.ax = o.ax * 0.6f + 14; o.oz = 1.6f; o.oy = -1.4f; } if (f.nadando || f.planando) { o.ax = s(t * 7 + l * 1.5f) * (f.planando ? 4 : 18); return; } if (!f.noChao && !f.voando) { o.ax += l * 16; } if (f.voando && !f.noChao) { o.ax = o.ax * 0.4f - 8 + s(t * 2 + l) * 5; } if (co.boca == 1 && pl == Corpo.BIPE) o.ax *= 0.8f; if (co.kl <= 0) o.ax += s(t * 1.4f + i0 + l) * 2; return; }
        if (pl == Corpo.AVE) { if (ar) { o.ax = -58; return; } if (f.sentado) { o.oy = -pc * 0.8f; return; } o.ax = c(g) * passo * 1.1f; return; }
        if (f.sentado) { if (o.seg == 1) { o.ax = 78; o.oy = -pc * 0.62f; o.oz = -pc * 0.10f; } else { o.ax = 6; } return; } if (f.dormindo) { o.ax = o.seg == 1 ? 70 : -70; return; } if (ar) { o.ax = o.seg == 1 ? -34 : 30; return; } if (f.nadando) { o.ax = c(t * 5 + fasePerna(pl, o.i, l, false, 0)) * 30; return; } if (esc > 0) o.oy = 0; if (galope > 0) o.ax *= 1 + galope * 0.35f; if (o.seg == 1 && pc >= 6) o.ax += 5; if (f.est == 1 && o.i == 0 && l > 0 && co.chifre > 0) o.ax += Math.max(0, s(t * 9)) * 40;
    }

    private static void braco(Modelo m, Osso o, Ficha f, int pl, float t, float i0, float amp, float w, float at, float prep, float magia, float bote, float pc, boolean ar) {
        Corpo co = m.corpo; float l = o.lado; if (o.i == 8) { o.ay = l * (s(t * 1.3f + i0 + l) * 7 + at * 30); o.az = l * (8 + s(t * 1.7f + l) * 5 + Math.max(at, prep) * 36); return; } if (o.i == 7) { o.az = l * (Math.abs(s(t * 2 + i0)) * 5 + amp * 26 + (f.nadando ? 30 + s(t * 6) * 22 : 0)); o.ax = f.nadando ? s(t * 6) * 20 : 0; return; }
        float g = w + (l > 0 ? Mth.PI : 0), sw = Mth.clamp(300 / (pc + 5), 14, 36) * amp; o.ax = c(g) * sw * (pl == Corpo.GOLEM ? 0.8f : 0.95f); o.az = l * (3 + s(t * 1.6f + i0) * 1.6f + (pl == Corpo.GOLEM ? 3 : 0));
        if (co.bracos == 3 && pl == Corpo.HUMANO) { o.ax *= 0.5f; if (f.raivoso) { o.ax += 40; o.az = l * 20 + s(t * 9 + l) * 6; } } if (l > 0 && f.dir || l < 0 && f.esq) o.ax = o.ax * 0.55f + 14;
        if (co.bracos == 1 && f.hostil && pl == Corpo.HUMANO) { o.ax = (f.raivoso ? 84 : 58) + s(t * 1.9f + i0 + l) * 5 + c(g) * amp * 6; o.az = -l * 2; }
        if (pl == Corpo.FLUTUA) { o.ax = 34 + s(t * 1.7f + i0 + l * 1.1f) * 12 + bote * 50 + prep * 30; o.az = l * (12 + s(t * 1.2f + i0) * 8); }
        if (f.montado && pl == Corpo.HUMANO) o.ax = 36; if (f.sentado && pl == Corpo.BIPE) o.ax = 20; if (f.agachado) o.ax += 18; if (!f.noChao && !f.voando && !f.montado && !f.nadando) { o.az += l * 16; o.ax += 8; } if (f.voando && !f.noChao) o.az += l * 9;
        if (f.nadando) { o.ax = 150 + s(t * 5 + l * 1.57f) * 46; o.az = l * (14 + c(t * 5 + l * 1.57f) * 14); } if (f.planando) { o.ax = 4; o.az = l * 22; }
        if (at > 0 && (l > 0 || co.bracos == 1 || pl == Corpo.BIPE && f.ind > 0.4f)) { float q = 1 - f.golpe; q = 1 - q * q * q * q; float s1 = s(q * Mth.PI), s2 = s(f.golpe * Mth.PI) * 0.75f; o.ax += s1 * 68 + s2 * 42; o.ay += s((float) Math.sqrt(f.golpe) * Mth.TAU) * 22; o.az += s(f.golpe * Mth.PI) * -20 * l; } if (f.golpeEsq > 0 && l < 0) { float s1 = s((float) Math.sqrt(f.golpeEsq) * Mth.PI); o.ax += s1 * 82; }
        if (pl == Corpo.GOLEM && (prep > 0 || bote > 0)) { o.ax = 160 * Math.max(prep, 0) + bote * 60 * (1 - prep); o.az = l * 10; } if (f.arco) { o.ax = 88 - f.cabPitch; o.ay = -f.cabYaw + (l > 0 ? 6 : -22 - 14 * f.arcoF); o.az = 0; if (l > 0) o.ay += 8; } if (f.bloqueia && l < 0) { o.ax = 34; o.ay = -34; } if (f.comendo && l > 0) { o.ax = 46 + s(t * 22) * 5; o.ay = 30; o.az = 0; }
        if (magia > 0) { o.ax = 120 + s(t * 7 + l) * 16; o.az = l * (24 + c(t * 6 + l) * 12); } if (prep > 0 && pl != Corpo.GOLEM && pl != Corpo.FLUTUA) o.ax += prep * 60;
    }

    private static void cauda(Osso o, Ficha f, Corpo co, int pl, float t, float i0, float e, float amp, float w, float prep, float morde) {
        if (o.seg == 3) { o.ax = -Math.min(38, amp * 26) + s(w * 2) * amp * 12; o.ay = s(w) * amp * 14; return; } if (o.seg == 5) { o.ax = -s(t * 1.8f + i0 - o.i * 0.3f) * 3 - (o.i < 3 ? prep * 7 : -morde * 26) - morde * 4; o.ay = s(t * 1.1f + i0 - o.i * 0.4f) * 3; return; }
        float feliz = f.sentado || f.pasta && !f.hostil ? 1 : 0.4f; switch (co.cauda) {
            case 1: o.ay = s(t * (co.pad == Corpo.LA ? 7 : 5 + e * 3) + i0) * (6 + pulso(t, 4 + e, 1.4f, f.ind) * 26); break;
            case 2: { float v = 1.6f + e * 1.6f; o.ay = s(t * v + i0 - o.i * 0.7f) * (8 + pulso(t, 5 + e * 2, 1.6f, f.ind) * 20) * (0.6f + feliz * 0.4f); o.ax = c(t * v * 0.6f + i0 - o.i * 0.6f) * 5 - amp * 9; break; }
            case 3: o.ay = s(t * (co.nc < 5 ? 5.5f + e * 3 : 1.8f) + i0 - o.i * 0.5f) * (co.nc < 5 ? 6 + feliz * 12 : 7) + s(w) * amp * 8; o.ax = -amp * 16 * (o.i == 0 ? 1 : 0.4f) + s(w * 2) * amp * 5; break;
            case 5: o.ax = s(t * 3 + i0) * 6; break;
            case 6: o.ay = s(t * (1.1f + e * 0.6f) + i0 - o.i * 0.65f) * (pl == Corpo.DRAGAO ? 7 : 8) + c(w - o.i * 0.7f) * amp * 11; o.ax = s(t * 0.8f + i0 - o.i * 0.5f) * 3; break;
            case 7: o.ax = s(t * 2 + i0) * 2 + pulso(t, 6 + e * 3, 0.5f, f.ind) * 12 + (f.voando && !f.noChao ? -10 : 0); o.ay = o.lado * (f.voando && !f.noChao ? 10 : 0); break;
            case 8: { float q = t * 6 + i0 - o.i * 0.9f; o.ay = s(q) * 12; o.ax = c(q * 0.8f) * 8; o.sx = o.sy = 1 + s(q * 2.1f) * 0.14f; break; }
            case 9: o.ay = s(t * (1.6f + e) + i0 - o.i * 0.45f) * 7 + s(w) * amp * 3; o.ax = c(t * 1.2f + i0 - o.i * 0.4f) * 3 - amp * 2; break;
            default:
        }
    }

    private static void segmento(Modelo m, Osso o, Ficha f, Corpo co, int pl, float t, float i0, float amp, float w, float prep, float bote) {
        if (pl == Corpo.PEIXE) { float v = 2.6f + f.vel * 9, a = 11 + Math.min(12, f.vel * 50), q = t * v - (o.i + 1) * 0.75f + i0; if (o.lado == 1) o.ax = s(q * 0.6f) * a * 0.8f; else o.ay = s(q) * a; return; } if (pl == Corpo.RASTEIRO) { o.ay = -c(w) * amp * 16 + s(t * 0.9f + i0) * 1.5f; if (f.nadando) o.ay = s(t * 3 - 1) * 14; return; } if (o.seg == 2) { o.ax = s(t * 1.3f + i0 - o.i * 0.6f) * 6 - bote * 14; o.az = c(t * 0.9f + i0 - o.i * 0.5f) * 6; return; }
        float larga = co.cl > 8 ? 0.42f : 0.62f, q = w * 0.9f - o.i * larga, a = (co.cl > 8 ? 13 : 21) * (0.35f + 0.65f * Math.min(1, amp * 1.6f)); if (f.voando) { q = t * 2.1f + i0 - o.i * 0.36f; o.ay = s(q) * 12; o.ax = c(q * 0.7f - o.i * 0.12f) * 9; } else { if (amp < 0.04f) q = t * 0.7f + i0 - o.i * larga; o.ay = s(q) * a; } if (o.i < 3 && (prep > 0 || f.raivoso) && !f.voando) { o.ax += o.i == 0 ? -26 : o.i == 1 ? 4 : 22; }
        if (o.i == 0 && (prep > 0 || f.raivoso) && !f.voando) o.oy += 0;
    }

    private static void asa(Osso o, Ficha f, Corpo co, int pl, float t, float i0, float e, boolean ar, float w, float amp, float morde) {
        float l = o.lado, v = Mth.clamp(46 / (float) Math.sqrt(Math.max(3, co.at) * Math.max(0.5f, co.escala)), 3.1f, 24); boolean voa = ar || pl == Corpo.MORCEGO;
        if (o.i >= 3) { boolean bor = co.at >= 8 && co.cl < 5 || co.pad == Corpo.ESTRELAS || co.pad == Corpo.FOLHAS; float vv = bor ? 11 : 62; boolean on = ar || f.voando; o.az = l * (on ? s(t * vv + i0 - (o.i - 3) * 0.5f) * (bor ? 56 : 34) + 14 : bor ? 58 + s(t * 1.5f + i0) * 22 : 12); if (!on && !bor) o.ay = -l * 46; if (pl == Corpo.FLUTUA) { o.az = l * (s(t * 16 + i0) * 40 + 10); } return; }
        if (voa) { float q = t * v + i0; boolean plana = f.vel > 0.12f && f.vy < 0.02f && s(t * 0.7f + i0 * 2) > 0.1f && pl != Corpo.MORCEGO; o.az = l * (plana ? 9 + s(t * 2) * 3 : s(q) * 46 + 8); o.ax = c(q) * 9; if (o.i == 2 && pl == Corpo.DRAGAO) o.az = l * (plana ? 12 + s(t * 1.7f) * 4 : s(q) * 38 + 12); if (f.planando) o.az = l * 6; return; }
        // pousado: asa recolhida ao lado do corpo
        if (o.i == 1) { o.ax = 84; o.ay = -l * 80; o.az = 0; float k = pulso(t, 7 + e * 4, 0.7f, f.ind) * s(t * 26); o.ay += l * k * 22; if (f.raivoso || f.est > 0) o.ay = -l * 40 + s(t * 16) * 14 * l; if (amp > 0.7f && pl == Corpo.AVE) o.ay += l * 18 + l * s(t * 18) * 14; }
        else { boolean dr = pl == Corpo.DRAGAO; o.az = l * (dr ? 38 : 54); o.ay = -l * (dr ? 48 : 40) + s(t * 1.1f + i0) * 3 * l; o.ax = 8; if (f.raivoso || f.est > 0) { o.ay = -l * 14; o.az = l * (30 + s(t * 5) * 8); } }
    }
    private static void asa2(Osso o, Ficha f, Corpo co, int pl, float t, float i0, float e, boolean ar) {
        float l = o.lado, v = Mth.clamp(46 / (float) Math.sqrt(Math.max(3, co.at) * Math.max(0.5f, co.escala)), 3.1f, 24); if (ar || pl == Corpo.MORCEGO) { float q = t * v + i0 - 1.0f; boolean plana = f.vel > 0.12f && f.vy < 0.02f && s(t * 0.7f + i0 * 2) > 0.1f && pl != Corpo.MORCEGO; o.az = l * (plana ? -5 : s(q) * 32 - 10); if (f.planando) o.az = -l * 4; return; }
        if (o.i == 1) { o.ay = l * 164; if (f.raivoso || f.est > 0) o.ay = l * 90; } else { o.az = -l * (pl == Corpo.DRAGAO ? 96 : 128); o.ay = -l * 12; if (f.raivoso || f.est > 0) o.az = -l * 52; }
    }
}

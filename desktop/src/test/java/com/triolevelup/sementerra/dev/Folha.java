package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.block.*;
import com.triolevelup.sementerra.item.*;
import com.triolevelup.sementerra.tex.*;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/** Folha de contato com os ladrilhos: Folha saida.png filtro inicio quantidade escala colunas rotulo. */
public final class Folha {
    static BufferedImage img(int t) { Canvas c = Tiles.paint(t); BufferedImage b = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB); for (int i = 0; i < 256; i++) b.setRGB(i & 15, i >> 4, c.p[i]); return b; }
    public static void main(String[] a) throws Exception {
        Items.init(); String f = a[1]; int ini = Integer.parseInt(a[2]), n = Integer.parseInt(a[3]), e = Integer.parseInt(a[4]), col = Integer.parseInt(a[5]); boolean rot = a.length > 6;
        List<Integer> l = new ArrayList<Integer>(); List<String> nm = new ArrayList<String>();
        if (f.equals("itens")) { for (Item i : Items.ALL) if (i.icone >= 0) { l.add(i.icone); nm.add(i.key); } } else if (f.equals("@espadas")) { for (Item i : com.triolevelup.sementerra.item.Swords.TODAS) { l.add(i.icone); nm.add(i.key); } } else if (f.startsWith("ovos")) { for (Item i : Items.ALL) if (i.icone >= 0 && i.key.startsWith("ovo_")) { l.add(i.icone); nm.add(i.key); } }
        else for (int i = 0; i < Tiles.count(); i++) if (f.equals("*") || f.equals("blocos") && !Tiles.name(i).startsWith("i_") || Tiles.name(i).contains(f)) { l.add(i); nm.add(Tiles.name(i)); }
        n = Math.min(n, l.size() - ini); int cw = 16 * e + 4, ch = 16 * e + (rot ? 14 : 4), lin = (n + col - 1) / col; BufferedImage o = new BufferedImage(col * cw, lin * ch, BufferedImage.TYPE_INT_RGB); Graphics2D g = o.createGraphics(); g.setColor(new Color(0x5A6A7A)); g.fillRect(0, 0, o.getWidth(), o.getHeight()); g.setFont(g.getFont().deriveFont(9f));
        for (int i = 0; i < n; i++) { int x = i % col * cw + 2, y = i / col * ch + 2; g.drawImage(img(l.get(ini + i)), x, y, 16 * e, 16 * e, null); if (rot) { g.setColor(Color.WHITE); String s = nm.get(ini + i); g.drawString(s.substring(0, Math.min(s.length(), cw / 5)), x, y + 16 * e + 9); } }
        ImageIO.write(o, "png", new File(a[0])); System.out.println(l.size() + " ladrilhos, mostrados " + n);
    }
}

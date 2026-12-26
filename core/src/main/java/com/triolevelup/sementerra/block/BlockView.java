package com.triolevelup.sementerra.block;

/** Leitura de blocos, usada tanto pelo mundo quanto pela malha. */
public interface BlockView {
    int id(int x, int y, int z);
    int meta(int x, int y, int z);
}

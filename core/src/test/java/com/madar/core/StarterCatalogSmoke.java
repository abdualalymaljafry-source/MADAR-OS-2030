package com.madar.core;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public final class StarterCatalogSmoke {
    private static void require(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    private static void rejected(String text) throws Exception {
        try {StarterCatalog.read(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));}
        catch(IOException expected){return;}
        throw new AssertionError("Malformed catalog accepted");
    }
    public static void main(String[] args) throws Exception {
        Path path=Path.of("app/src/main/assets",StarterCatalog.ASSET);
        List<StarterCatalog.Card> rows=StarterCatalog.read(Files.newInputStream(path));
        require(rows.size()>=45,"starter coverage");
        for(Domain.Section s:Domain.Section.values())require(StarterCatalog.search(rows,"",s).size()>=5,"section "+s);
        require(!StarterCatalog.search(rows,"مرحبًا",Domain.Section.LISAN).isEmpty(),"Arabic search");
        require(!StarterCatalog.search(rows,"hello",Domain.Section.LISAN).isEmpty(),"English search");
        require(StarterCatalog.search(rows,"hello",Domain.Section.AMANAH).isEmpty(),"section isolation");
        require(StarterCatalog.search(rows,"",null).size()==rows.size(),"all content");
        String raw=Files.readString(path);
        rejected("MADAR_STARTER_V1\n");
        rejected(raw.replaceFirst("MADAR_STARTER_V1","wrong"));
        rejected(raw+raw.lines().skip(1).findFirst().orElseThrow()+"\n");
        rejected(raw.replaceFirst("AMANAH","INVALID"));
        System.out.println("StarterCatalogSmoke: coverage, Arabic/English search, scope, malformed header, empty, duplicate and unknown section passed; "+rows.size()+" actual cards.");
    }
}

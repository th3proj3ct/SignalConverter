package org.example;

import java.util.HashMap;

public class Field {
    enum Type {
        Boolean, BooleanArray, ByteArray, Float4, Float8, Int1,Int2,Int4, Int8
    }
    String fieldName, path, opcPath;
    Type type;
    double byteOffset=-999;
    public static final HashMap<Type, Double> TYPE_TO_SIZE_MAP = new HashMap<>();

    public static final HashMap<Type, Integer> TYPE_TO_ID_MAP = new HashMap<>();
    public Field(String name, String type,String path, String opcPath){
        if (TYPE_TO_SIZE_MAP.isEmpty()) {
            initMaps();
        }
        this.fieldName=name;
        this.type=getTypeFromStr(type);
        this.path=path;
        this.opcPath=opcPath;
    }
    public int getTypeAttributeType(){
        return TYPE_TO_ID_MAP.get(type);
    }
    public Type getType(){
        return type;
    }
    private void initMaps() {
        TYPE_TO_SIZE_MAP.put(Type.Boolean, 0.1);
        TYPE_TO_SIZE_MAP.put(Type.BooleanArray, 0.1);
        TYPE_TO_SIZE_MAP.put(Type.ByteArray, 0.1);
        TYPE_TO_SIZE_MAP.put(Type.Float4, 4.0);
        TYPE_TO_SIZE_MAP.put(Type.Float8, 8.0);
        TYPE_TO_SIZE_MAP.put(Type.Int1, 1.0);
        TYPE_TO_SIZE_MAP.put(Type.Int2, 2.0);
        TYPE_TO_SIZE_MAP.put(Type.Int4, 4.0);
        TYPE_TO_SIZE_MAP.put(Type.Int8, 8.0);
        TYPE_TO_ID_MAP.put(Type.Boolean,1);
        TYPE_TO_ID_MAP.put(Type.BooleanArray,2);
//        TYPE_TO_ID_MAP.put(Type.Byte,1); //Where's byte
        TYPE_TO_ID_MAP.put(Type.Int1,4);
        TYPE_TO_ID_MAP.put(Type.Int2,5);
        TYPE_TO_ID_MAP.put(Type.ByteArray,6);
        TYPE_TO_ID_MAP.put(Type.Int4,7);
        TYPE_TO_ID_MAP.put(Type.Float4,8);
        TYPE_TO_ID_MAP.put(Type.Float8,9);
        TYPE_TO_ID_MAP.put(Type.Int8,10);
    }
    public static Type getTypeFromStr(String type){
        switch(type){
            case "Boolean": return Type.Boolean;
            case "BooleanArray": return Type.BooleanArray;
            case "ByteArray": return Type.ByteArray;
            case "Float4": return Type.Float4;
            case "Float8": return Type.Float8;
            case "Int1": return Type.Int1;
            case "Int2": return Type.Int2;
            case "Int4": return Type.Int4;
            case "Int8": return Type.Int8;
        }
        System.err.println("Could not find matching defined type for ["+type+"]");
        return null;
    }
}

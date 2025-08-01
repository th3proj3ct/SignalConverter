package org.example;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import static org.example.Field.TYPE_TO_SIZE_MAP;
import static org.example.FileIndices.*;

public class Signal {


    int startIndex = -9999;
    int endIndex = -9999;
    String name;
    ArrayList<Field> fields;
    //    HashMap<String, Type> fieldToTypeMap;
    HashMap<String, Double> fieldToOffsetMap;
    DecimalFormat df = new DecimalFormat("###0.0");
    ArrayList<Field> booleanFields;
    ArrayList<Field> nonBooleanFields;

    public void setstartIndex(int index) {
        startIndex = index;
    }

    public int getByteSize() {
        sortFields();
        double index = 0;
        int boolCnt = 0;
        for (Field field : booleanFields) {
            fieldToOffsetMap.put(field.fieldName, index);
//            System.out.println(name + "."+fieldName + " ["+ type + "] = " + df.format(index));
            index += TYPE_TO_SIZE_MAP.get(field.getType());
            boolCnt++;
            if (boolCnt > 7) {
                index = (int) Math.ceil(index);
                boolCnt = 0;
            }
        }
        index = Math.ceil(index);
        for (Field field : nonBooleanFields) {
            fieldToOffsetMap.put(field.fieldName, index);
//            System.out.println(name + "."+field.fieldName+ " ["+ field.type + "] = " + df.format(index));
            index += TYPE_TO_SIZE_MAP.get(field.getType());
        }
        return (int) Math.ceil(index);
    }

    public int getEndIndex() {
        return endIndex;
    }

    public Signal(String name) {
        this.name = name;
        fieldToOffsetMap = new HashMap<>();
        fields = new ArrayList<>();
        booleanFields = new ArrayList<>();
        nonBooleanFields = new ArrayList<>();
    }

    public void addField(String[] split) {
        if (Field.getTypeFromStr(split[DATA_TYPE_IDX]) == Field.Type.Boolean) {
            booleanFields.add(new Field(split[FIELD_NAME_IDX], split[DATA_TYPE_IDX], split[PATH_IDX], split[OPC_PATH_IDX]));
        } else {
            nonBooleanFields.add(new Field(split[FIELD_NAME_IDX], split[DATA_TYPE_IDX], split[PATH_IDX], split[OPC_PATH_IDX]));
        }
    }

    /**
     * This calculates the field offset (bit and byte information) for the signal and its fields
     */
    public void print(int startField) {
        sortFields();
        double index = startIndex;
        int boolCnt = 0;
        for (Field field : booleanFields) {
            field.byteOffset = index;
            fieldToOffsetMap.put(field.fieldName, index);
            System.out.println(name + "." + field.fieldName + " [" + field.getType() + "] = " + startField + "-" + df.format(index));
            index += TYPE_TO_SIZE_MAP.get(field.getType());
            boolCnt++;
            if (boolCnt > 7) {
                index = (int) Math.ceil(index);
                boolCnt = 0;
            }
        }
        index = Math.ceil(index);
        for (Field field : nonBooleanFields) {
            fieldToOffsetMap.put(field.fieldName, index);
            System.out.println(name + "." + field.fieldName + " [" + field.type + "] = " + startField + "-" + df.format(index));
            index += TYPE_TO_SIZE_MAP.get(field.getType());
        }
        endIndex = (int) Math.ceil(index);
    }

    public String getConfigOutput(int startField) {
        String retVal = "";
        sortFields();
        double index = startIndex;
        int boolCnt = 0;
        for (Field field : booleanFields) {
            field.byteOffset = index;
            fieldToOffsetMap.put(field.fieldName, index);

            retVal+="        {\n"+
                    "            \"OPCPath\":\""+field.opcPath+"\",\n"+
                    "            \"DataType\":"+field.getTypeAttributeType()+",\n"+
                    "            \"ByteOffset\":"+df.format(index)+",\n"+
                    "            \"Rate\":500\n"+
                    "        },\n";
//            System.out.println(name + "." + field.fieldName + " [" + field.getType() + "] = " + startField + "-" + df.format(index));
            index += TYPE_TO_SIZE_MAP.get(field.getType());
            boolCnt++;
            if (boolCnt > 7) {
                index = (int) Math.ceil(index);
                boolCnt = 0;
            }
        }
        index = Math.ceil(index);
        for (Field field : nonBooleanFields) {
            fieldToOffsetMap.put(field.fieldName, index);
            retVal+="        {\n"+
                    "            \"OPCPath\":\""+field.opcPath+"\",\n"+
                    "            \"DataType\":"+field.getTypeAttributeType()+",\n"+
                    "            \"ByteOffset\":"+df.format(index)+",\n"+
                    "            \"Rate\":500\n"+
                    "        },\n";
//            System.out.println(name + "." + field.fieldName + " [" + field.type + "] = " + startField + "-" + df.format(index));
            index += TYPE_TO_SIZE_MAP.get(field.getType());
        }
        retVal=retVal.substring(0,retVal.length()-2)+"\n";
        endIndex = (int) Math.ceil(index);
//        System.out.println(retVal);
        return retVal;
    }


    public void sortFields() {
//        booleanFields.sort(null);
//        nonBooleanFields.sort(null);
//        Map<String, Type> treeMap = new TreeMap<>(fieldToTypeMap);
//        for (String str : treeMap.keySet()) {
//            try {
//                if (treeMap.get(str).equals(Type.Boolean)) {
//                    booleanFields.add(str);
//                } else {
//                    nonBooleanFields.add(str);
//                }
//            }catch(Exception e){
//                System.err.println("Broke trying to do logic on "+str);
//                e.printStackTrace();
//            }
//        }
    }
}

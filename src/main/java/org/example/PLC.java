package org.example;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import static org.example.FileIndices.*;

public class PLC {
    String name;
    HashMap<String, Signal> signalMap;
    int startField;
protected static final int MAX_PACKET_BYTES=550;
    public PLC(String name) {
        this.name = name;
        if(name.contains("AUX")){
            startField=1000;
        }else if(name.contains("EPCS")){
            startField=2000;
        }else{
            startField=3000;
        }
        signalMap = new HashMap<>();
    }

    /**
     * Takes a line from the tag export and adds a signal object to its map,
     * or updates one if it already exists with a new field.  Signals are the parent value with multiple fields.
     * Eg. Signal: AUX/BilgeAndDrain/DGFCSD_LS_001
     * but 4 fields of ALARM_X, giving:
     * AUX/BilgeAndDrain/DGFCSD_LS_001/Alarm_1
     * AUX/BilgeAndDrain/DGFCSD_LS_001/Alarm_2
     * AUX/BilgeAndDrain/DGFCSD_LS_001/Alarm_3
     * AUX/BilgeAndDrain/DGFCSD_LS_001/Alarm_4
     *
     * @param split a line from the tag export already separated as a CSV
     * @throws Exception
     */
    public void addSignal(String[] split){
        //Get just the signal name, so take the field off
//        String signalName = split[PATH_IDX].replace("/"+split[FIELD_NAME_IDX],"");
        String signalName = split[OPC_PATH_IDX].replace("."+split[FIELD_NAME_IDX],"");
        System.out.println("Got signal name: "+signalName);
//        System.out.println("was supposed to get rid of "+split[FIELD_NAME_IDX]);
        if (!signalMap.containsKey(signalName)) {
            signalMap.put(signalName, new Signal(signalName));
        }
        signalMap.get(signalName).addField(split);
    }

    public void print() {
        int index = 0;
        System.out.println("===" + name + "====");
        Map<String, Signal> treeMap = new TreeMap<>(signalMap);
        for (String str : treeMap.keySet()) {
            String key = str;
            Signal signal = treeMap.get(key);
            if(index+signal.getByteSize()>=MAX_PACKET_BYTES){
                System.out.println("At index "+index+", next signal bytes are "+signal.getByteSize());
                index=0;
                startField++;
            }
            System.out.println("~~" + key + "~~");
            signal.setstartIndex(index);
            signal.print(startField);
            index = signal.getEndIndex();
            System.out.println("__" + name + "__");
        }
    }

    public String getConfigOutput(){
        String retVal="";
        int index = 0;
//        System.out.println("===" + name + "====");
        retVal+="\"L3HFields\":[\n"+
                "{\n"+
                "    \"FieldID\":"+startField+",\n"+
                "    \"Items\":[\n"+
                "     {,\n";
        Map<String, Signal> treeMap = new TreeMap<>(signalMap);
        for (String str : treeMap.keySet()) {
            String key = str;
            Signal signal = treeMap.get(key);
            if(index+signal.getByteSize()>=MAX_PACKET_BYTES){
//                System.out.println("At index "+index+", next signal bytes are "+signal.getByteSize());
                index=0;
                retVal+="    }\n"+
                        "]\n";
                startField++;
                retVal+="\"L3HFields\":[\n"+
                        "{\n"+
                        "    \"FieldID\":"+startField+",\n"+
                        "    \"Items\":[\n";
            }
//            System.out.println("~~" + key + "~~");
            signal.setstartIndex(index);
            retVal+=signal.getConfigOutput(startField);
//            signal.print(startField);
            index = signal.getEndIndex();
//            System.out.println("__" + name + "__");
        }
        retVal+="    }\n"+
                "]\n";
        System.out.println(retVal);
        return retVal;
    }
}

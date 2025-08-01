package org.example;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;

import static org.example.FileIndices.OPC_PATH_IDX;

// Press Shift twice to open the Search Everywhere dialog and type `show whitespaces`,
// then press Enter. You can now see whitespace characters in your code.

public class Main {
    private static HashMap<String, PLC> plcMap;

    public static void main(String[] args) {
        String fileName = "C:\\Users\\jesse\\Downloads\\trimmedCSV.csv";
        plcMap = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            ArrayList<String> newLines = new ArrayList<>();
            String line;
            br.readLine(); //skip heade row
            while ((line = br.readLine()) != null) {
                String[] split = line.split(",");
                try {
                    if (split.length>=6 && !split[OPC_PATH_IDX].isBlank()) {
                        String plcName = extractPLC(split[OPC_PATH_IDX]);
                        //If this is a new PLC we havent hit yet, make it
                        if (!plcMap.containsKey(plcName)) {
                            plcMap.put(plcName, new PLC(plcName));
                        }
                        //Put the signal in the PLC
                        plcMap.get(plcName).addSignal(split);
                    }
                } catch (Exception d) {
                    System.err.println("Broke on line [" + line + "]");
                    d.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        for (PLC plc : plcMap.values()) {
            plc.print();
//            plc.getConfigOutput();
            // ...
        }
    }

    private static String extractPLC(String fullPath) {
        try {
            String plcName = fullPath;
//            System.out.println("Got PLC: " + plcName);
            plcName = plcName.substring(plcName.indexOf("[") + 1);
//            System.out.println("Got PLC: " + plcName);
            plcName = plcName.substring(0, plcName.indexOf("]"));

//            System.out.println("Got PLC: " + plcName);
            if(plcName.contains("EPCS")){
                return "EPCS";
            }else if(plcName.contains("AUX")){
                return "AUX";
            }
            System.err.println("COULDNT FIND PLC NAME FOR ["+fullPath+"]");
            return null;
        } catch (Exception e) {
            System.err.println("broke trying to find PLC on line [" + fullPath + "]");
        }
        return null;
    }
}

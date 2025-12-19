package DCS_FuzzyLab.RoomHeatingSystem;

import java.io.FileNotFoundException;
import java.util.ArrayList;

import Components.Activation;
import Components.Condition;
import Components.GuardMapping;
import Components.PetriNet;
import Components.PetriNetWindow;
import Components.PetriTransition;
import DataObjects.DataFuzzy;
import DataObjects.DataTransfer;
import DataOnly.FLRS;
import DataOnly.FV;
import DataOnly.Fuzzy;
import DataOnly.PlaceNameWithWeight;
import DataOnly.TransferOperation;
import Enumerations.FZ;
import Enumerations.TransitionCondition;
import Enumerations.TransitionOperation;

public class ORC {

    public static void main(String[] args) throws FileNotFoundException {

        PetriNet pn = new PetriNet();
        pn.PetriNetName = "ORC";
        pn.NetworkPort = 1084;

        pn.SetInputFile("C:\\PetriInputData\\ORC.txt"); // outsideTemp

        // -------- FLRS: outsideTemp -> waterTempRef --------
        FLRS orcTable = new FLRS(
                new FV(FZ.PL), // NL -> very hot water
                new FV(FZ.PM), // NM
                new FV(FZ.PM), // ZR
                new FV(FZ.ZR), // PM
                new FV(FZ.NM)  // PL -> low water temp
        );

        // -------- Places --------
        DataFuzzy p0 = new DataFuzzy(); p0.SetName("P0"); pn.PlaceList.add(p0); // outsideTemp
        DataFuzzy p1 = new DataFuzzy(); p1.SetName("P1"); p1.SetValue(new Fuzzy(0.0F)); pn.PlaceList.add(p1);
        DataFuzzy p2 = new DataFuzzy(); p2.SetName("P2"); pn.PlaceList.add(p2);
        DataFuzzy p3 = new DataFuzzy(); p3.SetName("P3"); pn.PlaceList.add(p3);
        DataFuzzy p4 = new DataFuzzy(); p4.SetName("P4"); pn.PlaceList.add(p4);

        DataTransfer out = new DataTransfer();
        out.SetName("waterTempRef");
        out.Value = new TransferOperation("localhost", "1083", "P1"); // to HTC
        pn.PlaceList.add(out);

        // -------- T0: read input --------
        PetriTransition t0 = new PetriTransition(pn);
        t0.TransitionName = "T0";
        t0.InputPlaceName.add("P0");

        GuardMapping g0 = new GuardMapping();
        g0.condition = new Condition(t0, "P0", TransitionCondition.NotNull);

        ArrayList<PlaceNameWithWeight> in0 = new ArrayList<>();
        in0.add(new PlaceNameWithWeight("P0", 1F));

        ArrayList<String> out0 = new ArrayList<>();
        out0.add("P2");
        out0.add("P3");

        g0.Activations.add(new Activation(t0, orcTable, in0, TransitionOperation.FLRS, out0));
        t0.GuardMappingList.add(g0);
        pn.Transitions.add(t0);

        // -------- T1: feedback --------
        PetriTransition t1 = new PetriTransition(pn);
        t1.TransitionName = "T1";
        t1.InputPlaceName.add("P2");

        GuardMapping g1 = new GuardMapping();
        g1.condition = new Condition(t1, "P2", TransitionCondition.NotNull);
        g1.Activations.add(new Activation(t1, "P2", TransitionOperation.Move, "P1"));

        t1.GuardMappingList.add(g1);
        t1.Delay = 1;
        pn.Transitions.add(t1);

        // -------- T2: process --------
        PetriTransition t2 = new PetriTransition(pn);
        t2.TransitionName = "T2";
        t2.InputPlaceName.add("P3");

        GuardMapping g2 = new GuardMapping();
        g2.condition = new Condition(t2, "P3", TransitionCondition.NotNull);

        ArrayList<PlaceNameWithWeight> in2 = new ArrayList<>();
        in2.add(new PlaceNameWithWeight("P3", 1F));

        ArrayList<String> out2 = new ArrayList<>();
        out2.add("P4");

        g2.Activations.add(new Activation(t2, orcTable, in2, TransitionOperation.FLRS, out2));
        t2.GuardMappingList.add(g2);
        pn.Transitions.add(t2);

        // -------- T3: send to HTC --------
        PetriTransition t3 = new PetriTransition(pn);
        t3.TransitionName = "T3";
        t3.InputPlaceName.add("P4");

        GuardMapping g3 = new GuardMapping();
        g3.condition = new Condition(t3, "P4", TransitionCondition.NotNull);
        g3.Activations.add(new Activation(t3, "P4", TransitionOperation.SendOverNetwork, "waterTempRef"));

        t3.GuardMappingList.add(g3);
        pn.Transitions.add(t3);

        // -------- RUN --------
        System.out.println("ORC started");
        pn.Delay = 500;
        pn.ShowLogInWindow = true;

        PetriNetWindow frame = new PetriNetWindow(false);
        frame.petriNet = pn;
        frame.setVisible(true);
    }
}

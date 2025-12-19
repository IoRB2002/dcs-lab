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
import Enumerations.LogicConnector;
import Enumerations.TransitionCondition;
import Enumerations.TransitionOperation;

public class HTC_PIController {

    public static void main(String[] args) throws FileNotFoundException {

        PetriNet pn = new PetriNet();
        pn.PetriNetName = "HTC PI Controller";
        pn.NetworkPort = 1083;

        pn.SetInputFile("C:\\PetriInputData\\HTC.txt");

        // ================= FLRS =================

        FLRS reader = new FLRS(
                new FV(FZ.NL), new FV(FZ.NM), new FV(FZ.ZR), new FV(FZ.PM), new FV(FZ.PL),
                new FV(FZ.NL), new FV(FZ.NM), new FV(FZ.ZR), new FV(FZ.PM), new FV(FZ.PL),
                new FV(FZ.NL), new FV(FZ.NM), new FV(FZ.ZR), new FV(FZ.PM), new FV(FZ.PL),
                new FV(FZ.NL), new FV(FZ.NM), new FV(FZ.ZR), new FV(FZ.PM), new FV(FZ.PL),
                new FV(FZ.NL), new FV(FZ.NM), new FV(FZ.ZR), new FV(FZ.PM), new FV(FZ.PL)
        );

        FLRS doubleChannelDifferentiator = new FLRS(
                new FV(FZ.ZR, FZ.ZR), new FV(FZ.NM, FZ.NM), new FV(FZ.NL, FZ.NL), new FV(FZ.NL, FZ.NL), new FV(FZ.NL, FZ.NL),
                new FV(FZ.PM, FZ.PM), new FV(FZ.ZR, FZ.ZR), new FV(FZ.NM, FZ.NM), new FV(FZ.NL, FZ.NL), new FV(FZ.NL, FZ.NL),
                new FV(FZ.PL, FZ.PL), new FV(FZ.PM, FZ.PM), new FV(FZ.ZR, FZ.ZR), new FV(FZ.NM, FZ.NM), new FV(FZ.NL, FZ.NL),
                new FV(FZ.PL, FZ.PL), new FV(FZ.PL, FZ.PL), new FV(FZ.PM, FZ.PM), new FV(FZ.ZR, FZ.ZR), new FV(FZ.NM, FZ.NM),
                new FV(FZ.PL, FZ.PL), new FV(FZ.PL, FZ.PL), new FV(FZ.PL, FZ.PL), new FV(FZ.PM, FZ.PM), new FV(FZ.ZR, FZ.ZR)
        );

        FLRS doubleChannelAdder = new FLRS(
                new FV(FZ.NL, FZ.NL), new FV(FZ.NL, FZ.NL), new FV(FZ.NL, FZ.NL), new FV(FZ.NM, FZ.NM), new FV(FZ.ZR, FZ.ZR),
                new FV(FZ.NL, FZ.NL), new FV(FZ.NL, FZ.NL), new FV(FZ.NM, FZ.NM), new FV(FZ.ZR, FZ.ZR), new FV(FZ.PM, FZ.PM),
                new FV(FZ.NL, FZ.NL), new FV(FZ.NM, FZ.NM), new FV(FZ.ZR, FZ.ZR), new FV(FZ.PM, FZ.PM), new FV(FZ.PL, FZ.PL),
                new FV(FZ.NM, FZ.NM), new FV(FZ.ZR, FZ.ZR), new FV(FZ.PM, FZ.PM), new FV(FZ.PL, FZ.PL), new FV(FZ.PL, FZ.PL),
                new FV(FZ.ZR, FZ.ZR), new FV(FZ.PM, FZ.PM), new FV(FZ.PL, FZ.PL), new FV(FZ.PL, FZ.PL), new FV(FZ.PL, FZ.PL)
        );

        FLRS OneXOneDefaultTable = new FLRS(
                new FV(FZ.NL), new FV(FZ.NM), new FV(FZ.ZR), new FV(FZ.PM), new FV(FZ.PL)
        );

        // ================= PLACES =================

        DataFuzzy p0 = new DataFuzzy(); p0.SetName("P0"); p0.SetValue(new Fuzzy(0.0F)); pn.PlaceList.add(p0);
        DataFuzzy p1 = new DataFuzzy(); p1.SetName("P1"); pn.PlaceList.add(p1);
        DataFuzzy p2 = new DataFuzzy(); p2.SetName("P2"); pn.PlaceList.add(p2);
        DataFuzzy p3 = new DataFuzzy(); p3.SetName("P3"); p3.SetValue(new Fuzzy(0.3F)); pn.PlaceList.add(p3);
        DataFuzzy p4 = new DataFuzzy(); p4.SetName("P4"); pn.PlaceList.add(p4);
        DataFuzzy p5 = new DataFuzzy(); p5.SetName("P5"); pn.PlaceList.add(p5);
        DataFuzzy p6 = new DataFuzzy(); p6.SetName("P6"); p6.SetValue(new Fuzzy(0.0F)); pn.PlaceList.add(p6);
        DataFuzzy p7 = new DataFuzzy(); p7.SetName("P7"); pn.PlaceList.add(p7);

        // Integral memory
        DataFuzzy p9 = new DataFuzzy();
        p9.SetName("P9");
        p9.SetValue(new Fuzzy(0.0F));
        pn.PlaceList.add(p9);

        DataTransfer gascmd = new DataTransfer();
        gascmd.SetName("gascmd");
        gascmd.Value = new TransferOperation("localhost", "1081", "u");
        pn.PlaceList.add(gascmd);

        // ================= TRANSITIONS =================

        // T0 – error
        PetriTransition t0 = new PetriTransition(pn);
        t0.TransitionName = "T0";
        t0.InputPlaceName.add("P0");
        t0.InputPlaceName.add("P1");

        Condition t0c1 = new Condition(t0, "P0", TransitionCondition.NotNull);
        Condition t0c2 = new Condition(t0, "P1", TransitionCondition.NotNull);
        t0c1.SetNextCondition(LogicConnector.AND, t0c2);

        GuardMapping g0 = new GuardMapping();
        g0.condition = t0c1;

        ArrayList<PlaceNameWithWeight> in0 = new ArrayList<>();
        in0.add(new PlaceNameWithWeight("P0", 1F));
        in0.add(new PlaceNameWithWeight("P1", 1F));

        ArrayList<String> out0 = new ArrayList<>();
        out0.add("P2");

        g0.Activations.add(new Activation(t0, reader, in0, TransitionOperation.FLRS, out0));
        t0.GuardMappingList.add(g0);
        pn.Transitions.add(t0);

        // T1 – differentiation
        PetriTransition t1 = new PetriTransition(pn);
        t1.TransitionName = "T1";
        t1.InputPlaceName.add("P2");
        t1.InputPlaceName.add("P3");

        Condition t1c1 = new Condition(t1, "P2", TransitionCondition.NotNull);
        Condition t1c2 = new Condition(t1, "P3", TransitionCondition.NotNull);
        t1c1.SetNextCondition(LogicConnector.AND, t1c2);

        GuardMapping g1 = new GuardMapping();
        g1.condition = t1c1;

        ArrayList<PlaceNameWithWeight> in1 = new ArrayList<>();
        in1.add(new PlaceNameWithWeight("P2", 1F));
        in1.add(new PlaceNameWithWeight("P3", 1F));

        ArrayList<String> out1 = new ArrayList<>();
        out1.add("P4");
        out1.add("P5");

        g1.Activations.add(new Activation(t1, doubleChannelDifferentiator, in1, TransitionOperation.FLRS, out1));
        t1.GuardMappingList.add(g1);
        pn.Transitions.add(t1);

        // T4 – P + I
        PetriTransition t4 = new PetriTransition(pn);
        t4.TransitionName = "T4";
        t4.InputPlaceName.add("P4");
        t4.InputPlaceName.add("P9");

        Condition t4c1 = new Condition(t4, "P4", TransitionCondition.NotNull);
        Condition t4c2 = new Condition(t4, "P9", TransitionCondition.NotNull);
        t4c1.SetNextCondition(LogicConnector.AND, t4c2);

        GuardMapping g4 = new GuardMapping();
        g4.condition = t4c1;

        ArrayList<PlaceNameWithWeight> in4 = new ArrayList<>();
        in4.add(new PlaceNameWithWeight("P4", 1.2F)); // Kp
        in4.add(new PlaceNameWithWeight("P9", 0.3F)); // Ki

        ArrayList<String> out4 = new ArrayList<>();
        out4.add("P7");
        out4.add("P9");

        g4.Activations.add(new Activation(t4, doubleChannelAdder, in4, TransitionOperation.FLRS, out4));
        t4.GuardMappingList.add(g4);
        t4.Delay = 1;
        pn.Transitions.add(t4);

        // T2 – send command
        PetriTransition t2 = new PetriTransition(pn);
        t2.TransitionName = "T2";
        t2.InputPlaceName.add("P7");

        Condition t2c = new Condition(t2, "P7", TransitionCondition.NotNull);

        GuardMapping g2 = new GuardMapping();
        g2.condition = t2c;
        g2.Activations.add(new Activation(t2, "P7", TransitionOperation.SendOverNetwork, "gascmd"));

        t2.GuardMappingList.add(g2);
        pn.Transitions.add(t2);

        // ================= RUN =================

        System.out.println("HTC PI Controller started");
        pn.Delay = 500;
        pn.ShowLogInWindow = true;

        PetriNetWindow frame = new PetriNetWindow(false);
        frame.petriNet = pn;
        frame.setVisible(true);
    }
}

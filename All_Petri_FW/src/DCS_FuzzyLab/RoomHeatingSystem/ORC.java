
package DCS_FuzzyLab.RoomHeatingSystem;

import java.io.FileNotFoundException;
import java.util.ArrayList;

import Components.*;
import DataObjects.*;
import DataOnly.*;
import Enumerations.*;

public class ORC {
    public static void main(String[] args) throws FileNotFoundException {

        PetriNet pn = new PetriNet();
        pn.PetriNetName = "Outside Reference Calculator";
        pn.NetworkPort = 1084;

        pn.SetInputFile(
                "D:\\AUT AN 4 SEM 1\\Distributed Control Systems\\Laboratory\\DCS_LabWork\\PetriInputData\\ORC.txt"
        );

        // 25 rules: copies the second input to two outputs
        FLRS splitter = new FLRS(
                new FV(FZ.NL, FZ.NL), new FV(FZ.NM, FZ.NM), new FV(FZ.ZR, FZ.ZR), new FV(FZ.PM, FZ.PM), new FV(FZ.PL, FZ.PL),
                new FV(FZ.NL, FZ.NL), new FV(FZ.NM, FZ.NM), new FV(FZ.ZR, FZ.ZR), new FV(FZ.PM, FZ.PM), new FV(FZ.PL, FZ.PL),
                new FV(FZ.NL, FZ.NL), new FV(FZ.NM, FZ.NM), new FV(FZ.ZR, FZ.ZR), new FV(FZ.PM, FZ.PM), new FV(FZ.PL, FZ.PL),
                new FV(FZ.NL, FZ.NL), new FV(FZ.NM, FZ.NM), new FV(FZ.ZR, FZ.ZR), new FV(FZ.PM, FZ.PM), new FV(FZ.PL, FZ.PL),
                new FV(FZ.NL, FZ.NL), new FV(FZ.NM, FZ.NM), new FV(FZ.ZR, FZ.ZR), new FV(FZ.PM, FZ.PM), new FV(FZ.PL, FZ.PL)
        );

        // 5 rules: inverse outside temperature
        FLRS estimator = new FLRS(
                new FV(FZ.PL),
                new FV(FZ.PM),
                new FV(FZ.ZR),
                new FV(FZ.NM),
                new FV(FZ.NL)
        );

        // 5 rules: keep the same value
        FLRS passThrough = new FLRS(
                new FV(FZ.NL),
                new FV(FZ.NM),
                new FV(FZ.ZR),
                new FV(FZ.PM),
                new FV(FZ.PL)
        );

        splitter.Print();
        estimator.Print();
        passThrough.Print();

        // PLACES

        DataFuzzy p0 = new DataFuzzy();
        p0.SetName("P0");
        p0.SetValue(new Fuzzy(0.0F));
        pn.PlaceList.add(p0);

        DataFuzzy p1 = new DataFuzzy();
        p1.SetName("P1"); // Outside temperature
        pn.PlaceList.add(p1);

        DataFuzzy p2 = new DataFuzzy();
        p2.SetName("P2");
        pn.PlaceList.add(p2);

        DataFuzzy p3 = new DataFuzzy();
        p3.SetName("P3");
        pn.PlaceList.add(p3);

        DataFuzzy p4 = new DataFuzzy();
        p4.SetName("P4"); // Estimated water reference
        pn.PlaceList.add(p4);

        DataFuzzy p5 = new DataFuzzy();
        p5.SetName("P5"); // Final water reference
        pn.PlaceList.add(p5);

        DataTransfer waterRefOut = new DataTransfer();
        waterRefOut.SetName("waterRefOut");
        waterRefOut.Value =
                new TransferOperation("localhost", "1083", "P1");
        pn.PlaceList.add(waterRefOut);

        // T0: Split the outside temperature to P2 and P3

        PetriTransition t0 = new PetriTransition(pn);
        t0.TransitionName = "T0";
        t0.InputPlaceName.add("P0");
        t0.InputPlaceName.add("P1");

        Condition t0c1 =
                new Condition(t0, "P0", TransitionCondition.NotNull);
        Condition t0c2 =
                new Condition(t0, "P1", TransitionCondition.NotNull);

        t0c1.SetNextCondition(LogicConnector.AND, t0c2);

        GuardMapping t0g = new GuardMapping();
        t0g.condition = t0c1;

        ArrayList<PlaceNameWithWeight> input0 = new ArrayList<>();
        input0.add(new PlaceNameWithWeight("P0", 1F));
        input0.add(new PlaceNameWithWeight("P1", 1F));

        ArrayList<String> output0 = new ArrayList<>();
        output0.add("P2");
        output0.add("P3");

        t0g.Activations.add(
                new Activation(
                        t0, splitter, input0,
                        TransitionOperation.FLRS, output0
                )
        );

        t0.GuardMappingList.add(t0g);
        t0.Delay = 0;
        pn.Transitions.add(t0);

        // T1: Return P2 to P0 after one tick

        PetriTransition t1 = new PetriTransition(pn);
        t1.TransitionName = "T1";
        t1.InputPlaceName.add("P2");

        GuardMapping t1g = new GuardMapping();
        t1g.condition =
                new Condition(t1, "P2", TransitionCondition.NotNull);

        ArrayList<PlaceNameWithWeight> input1 = new ArrayList<>();
        input1.add(new PlaceNameWithWeight("P2", 1F));

        ArrayList<String> output1 = new ArrayList<>();
        output1.add("P0");

        t1g.Activations.add(
                new Activation(
                        t1, passThrough, input1,
                        TransitionOperation.FLRS, output1
                )
        );

        t1.GuardMappingList.add(t1g);
        t1.Delay = 1;
        pn.Transitions.add(t1);

        // T2: Estimate water temperature from outside temperature

        PetriTransition t2 = new PetriTransition(pn);
        t2.TransitionName = "T2";
        t2.InputPlaceName.add("P3");

        GuardMapping t2g = new GuardMapping();
        t2g.condition =
                new Condition(t2, "P3", TransitionCondition.NotNull);

        ArrayList<PlaceNameWithWeight> input2 = new ArrayList<>();
        input2.add(new PlaceNameWithWeight("P3", 1F));

        ArrayList<String> output2 = new ArrayList<>();
        output2.add("P4");

        t2g.Activations.add(
                new Activation(
                        t2, estimator, input2,
                        TransitionOperation.FLRS, output2
                )
        );

        t2.GuardMappingList.add(t2g);
        t2.Delay = 0;
        pn.Transitions.add(t2);

        // T3: Send water reference to HTC_PI and save in P5

        PetriTransition t3 = new PetriTransition(pn);
        t3.TransitionName = "T3";
        t3.InputPlaceName.add("P4");

        GuardMapping t3g = new GuardMapping();
        t3g.condition =
                new Condition(t3, "P4", TransitionCondition.NotNull);

        t3g.Activations.add(
                new Activation(
                        t3, "P4",
                        TransitionOperation.SendOverNetwork,
                        "waterRefOut"
                )
        );

        t3g.Activations.add(
                new Activation(
                        t3, "P4",
                        TransitionOperation.Move,
                        "P5"
                )
        );

        t3.GuardMappingList.add(t3g);
        t3.Delay = 0;
        pn.Transitions.add(t3);

        // START

        System.out.println("ORC started");
        pn.Delay = 500;
        pn.ShowLogInWindow = true;

        PetriNetWindow frame = new PetriNetWindow(false);
        frame.petriNet = pn;
        frame.setVisible(true);
    }
}

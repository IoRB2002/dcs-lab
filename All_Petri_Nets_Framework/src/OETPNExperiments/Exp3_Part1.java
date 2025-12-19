package OETPNExperiments;

import java.util.ArrayList;

import Components.Activation;
import Components.Condition;
import Components.GuardMapping;
import Components.PetriNet;
import Components.PetriNetWindow;
import Components.PetriTransition;
import DataObjects.DataFloat;
import DataObjects.DataSubPetriNet;
import DataObjects.DataTransfer;
import DataOnly.SubPetri;
import DataOnly.TransferOperation;
import Enumerations.LogicConnector;
import Enumerations.TransitionCondition;
import Enumerations.TransitionOperation;

public class Exp3_Part1 {

	// ----------------------- SubPetri A ------------------------------------
	public static PetriNet PN3A() {
		PetriNet mpn = new PetriNet();
		mpn.PetriNetName = "PN3A";
		mpn.NetworkPort = 0;

		DataFloat constantVal1 = new DataFloat();
		constantVal1.SetName("constantVal1");
		constantVal1.SetValue(0.1f); // A: +0.1
		mpn.ConstantPlaceList.add(constantVal1);

		DataFloat constantVal2 = new DataFloat();
		constantVal2.SetName("constantVal2");
		constantVal2.SetValue(3.0f);
		mpn.ConstantPlaceList.add(constantVal2);

		DataFloat p31 = new DataFloat(); p31.SetName("p31"); mpn.PlaceList.add(p31);
		DataFloat p32 = new DataFloat(); p32.SetName("p32"); mpn.PlaceList.add(p32);
		DataFloat p33 = new DataFloat(); p33.SetName("p33"); mpn.PlaceList.add(p33);
		DataFloat p34 = new DataFloat(); p34.SetName("p34"); mpn.PlaceList.add(p34);

		DataTransfer p35 = new DataTransfer();
		p35.SetName("p35");
		p35.Value = new TransferOperation("localhost", "1080", "p6");
		mpn.PlaceList.add(p35);

		DataFloat p36 = new DataFloat(); p36.SetName("p36"); mpn.PlaceList.add(p36);

		// T31
		PetriTransition t31 = new PetriTransition(mpn);
		t31.TransitionName = "t31";
		t31.InputPlaceName.add("p31");

		Condition T31Ct1 = new Condition(t31, "p31", TransitionCondition.NotNull);

		GuardMapping grdT31 = new GuardMapping();
		grdT31.condition = T31Ct1;

		ArrayList<String> lstInput = new ArrayList<String>();
		lstInput.add("p31");
		lstInput.add("constantVal1");
		grdT31.Activations.add(new Activation(t31, lstInput, TransitionOperation.Add, "p36"));
		grdT31.Activations.add(new Activation(t31, lstInput, TransitionOperation.Add, "p32"));

		t31.GuardMappingList.add(grdT31);
		t31.Delay = 1;
		mpn.Transitions.add(t31);

		// T32
		PetriTransition t32 = new PetriTransition(mpn);
		t32.TransitionName = "t32";
		t32.InputPlaceName.add("p32");

		Condition T32Ct1 = new Condition(t32, "p32", TransitionCondition.NotNull);

		GuardMapping grdT32 = new GuardMapping();
		grdT32.condition = T32Ct1;

		grdT32.Activations.add(new Activation(t32, "p32", TransitionOperation.Move, "p33"));
		grdT32.Activations.add(new Activation(t32, "p32", TransitionOperation.Move, "p34"));

		t32.GuardMappingList.add(grdT32);
		t32.Delay = 0;
		mpn.Transitions.add(t32);

		// T33
		PetriTransition t33 = new PetriTransition(mpn);
		t33.TransitionName = "t33";
		t33.InputPlaceName.add("p34");

		Condition T33Ct1 = new Condition(t33, "p34", TransitionCondition.NotNull);

		GuardMapping grdT33 = new GuardMapping();
		grdT33.condition = T33Ct1;

		grdT33.Activations.add(new Activation(t33, "p34", TransitionOperation.SendOverNetwork, "p35"));
		grdT33.Activations.add(new Activation(t33, "p34", TransitionOperation.Move, "p31"));

		t33.GuardMappingList.add(grdT33);
		t33.Delay = 0;
		mpn.Transitions.add(t33);

		// T34
		PetriTransition t34 = new PetriTransition(mpn);
		t34.TransitionName = "t34";
		t34.InputPlaceName.add("p33");

		Condition t34Ct1 = new Condition(t34, "p33", TransitionCondition.NotNull);
		Condition t34Ct2 = new Condition(t34, "p33", TransitionCondition.MoreThanOrEqual, "constantVal2");
		t34Ct1.SetNextCondition(LogicConnector.AND, t34Ct2);

		GuardMapping grdT34 = new GuardMapping();
		grdT34.condition = t34Ct1;
		grdT34.Activations.add(new Activation(t34, "", TransitionOperation.StopPetriNet, ""));
		t34.GuardMappingList.add(grdT34);

		t34.Delay = 0;
		mpn.Transitions.add(t34);

		mpn.Delay = 1000;
		return mpn;
	}

	// ----------------------- SubPetri B ------------------------------------
	public static PetriNet PN3B() {
		PetriNet mpn = PN3A();
		mpn.PetriNetName = "PN3B";
		((DataFloat) mpn.ConstantPlaceList.get(0)).SetValue(0.2f); // B: +0.2 (doar ca să vezi diferența)
		return mpn;
	}

	public static void main(String[] args) {
		PetriNet pn = new PetriNet();
		pn.PetriNetName = "PN1";
		pn.NetworkPort = 1080;

		// constant pentru comparația cu p2
		DataFloat const2 = new DataFloat();
		const2.SetName("const2");
		const2.SetValue(2.0f);
		pn.ConstantPlaceList.add(const2);

		// PN3A constant
		DataSubPetriNet SPA = new DataSubPetriNet();
		SPA.SetName("PN3A");
		SPA.SetValue(new SubPetri(PN3A()));
		pn.ConstantPlaceList.add(SPA);

		// PN3B constant
		DataSubPetriNet SPB = new DataSubPetriNet();
		SPB.SetName("PN3B");
		SPB.SetValue(new SubPetri(PN3B()));
		pn.ConstantPlaceList.add(SPB);

		DataFloat p1 = new DataFloat();
		p1.SetName("p1");
		p1.SetValue(2.0f);
		pn.PlaceList.add(p1);

		DataFloat p2 = new DataFloat();
		p2.SetName("p2");
		p2.SetValue(2.0f); // se schimbă din InputFloat
		pn.PlaceList.add(p2);

		DataSubPetriNet p3 = new DataSubPetriNet();
		p3.SetName("p3");
		pn.PlaceList.add(p3);

		DataTransfer p3Send = new DataTransfer();
		p3Send.SetName("p3Send");
		p3Send.Value = new TransferOperation("localhost", "1090", "p22");
		pn.PlaceList.add(p3Send);

		DataFloat p4 = new DataFloat(); p4.SetName("p4"); pn.PlaceList.add(p4);
		DataFloat p5 = new DataFloat(); p5.SetName("p5"); pn.PlaceList.add(p5);
		DataFloat p6 = new DataFloat(); p6.SetName("p6"); pn.PlaceList.add(p6);
		DataFloat p7 = new DataFloat(); p7.SetName("p7"); pn.PlaceList.add(p7);

		// T1 ------------------------------------------------
		PetriTransition t1 = new PetriTransition(pn);
		t1.TransitionName = "t1";
		t1.InputPlaceName.add("p1");
		t1.InputPlaceName.add("p2");

		// Guard A: p1 not null AND p2 < const2  -> PN3A
		Condition A1 = new Condition(t1, "p1", TransitionCondition.NotNull);
		Condition A2 = new Condition(t1, "p2", TransitionCondition.LessThan, "const2");
		A1.SetNextCondition(LogicConnector.AND, A2);

		GuardMapping grdA = new GuardMapping();
		grdA.condition = A1;
		grdA.Activations.add(new Activation(t1, "PN3A", TransitionOperation.Move, "p3"));
		grdA.Activations.add(new Activation(t1, "p1", TransitionOperation.Move, "p4"));
		grdA.Activations.add(new Activation(t1, "p2", TransitionOperation.Move, "p3-p31"));
		t1.GuardMappingList.add(grdA);

		// Guard B: p1 not null AND p2 >= const2 -> PN3B
		Condition B1 = new Condition(t1, "p1", TransitionCondition.NotNull);
		Condition B2 = new Condition(t1, "p2", TransitionCondition.MoreThanOrEqual, "const2");
		B1.SetNextCondition(LogicConnector.AND, B2);

		GuardMapping grdB = new GuardMapping();
		grdB.condition = B1;
		grdB.Activations.add(new Activation(t1, "PN3B", TransitionOperation.Move, "p3"));
		grdB.Activations.add(new Activation(t1, "p1", TransitionOperation.Move, "p4"));
		grdB.Activations.add(new Activation(t1, "p2", TransitionOperation.Move, "p3-p31"));
		t1.GuardMappingList.add(grdB);

		t1.Delay = 0;
		pn.Transitions.add(t1);

		// T1Send ------------------------------------------------
		PetriTransition t1Send = new PetriTransition(pn);
		t1Send.TransitionName = "t1Send";
		t1Send.InputPlaceName.add("p3");

		Condition T1SendCt1 = new Condition(t1Send, "p3", TransitionCondition.NotNull);

		GuardMapping grdT1Send = new GuardMapping();
		grdT1Send.condition = T1SendCt1;
		grdT1Send.Activations.add(new Activation(t1Send, "p3", TransitionOperation.SendPetriNetOverNetwork, "p3Send"));
		t1Send.GuardMappingList.add(grdT1Send);
		t1Send.Delay = 0;
		pn.Transitions.add(t1Send);

		// T2 ------------------------------------------------
		PetriTransition t2 = new PetriTransition(pn);
		t2.TransitionName = "t2";
		t2.InputPlaceName.add("p5");
		t2.InputPlaceName.add("p6");

		Condition T2Ct1 = new Condition(t2, "p5", TransitionCondition.NotNull);
		Condition T2Ct2 = new Condition(t2, "p6", TransitionCondition.NotNull);
		T2Ct1.SetNextCondition(LogicConnector.AND, T2Ct2);

		GuardMapping grdT2 = new GuardMapping();
		grdT2.condition = T2Ct1;
		grdT2.Activations.add(new Activation(t2, "p5", TransitionOperation.Move, "p1"));
		grdT2.Activations.add(new Activation(t2, "p6", TransitionOperation.Move, "p7"));
		t2.GuardMappingList.add(grdT2);
		t2.Delay = 0;
		pn.Transitions.add(t2);

		// T3 ------------------------------------------------
		PetriTransition t3 = new PetriTransition(pn);
		t3.TransitionName = "t3";
		t3.InputPlaceName.add("p4");

		Condition T3Ct1 = new Condition(t3, "p4", TransitionCondition.NotNull);

		GuardMapping grdT3 = new GuardMapping();
		grdT3.condition = T3Ct1;
		grdT3.Activations.add(new Activation(t3, "p4", TransitionOperation.Move, "p5"));
		t3.GuardMappingList.add(grdT3);
		t3.Delay = 1;
		pn.Transitions.add(t3);

		System.out.println("Exp3 part 1 (Ex2) started \n ------------------------------");
		pn.Delay = 5000;

		PetriNetWindow frame = new PetriNetWindow(false);
		frame.petriNet = pn;
		frame.setVisible(true);
	}
}

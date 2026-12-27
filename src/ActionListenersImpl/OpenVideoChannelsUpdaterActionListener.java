package ActionListenersImpl;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;

import ApplicationBuilder.ApplicationBuilder;
import ObjectTypeConversion.ContainerLocationAndDimensionToString;
import ObjectTypeConversion.FileSelection;
import Params.KeepSelection;
import WidgetComponents.JButtonArray;
import WidgetComponents.JButtonLengthLimited;
import WidgetComponents.OpenVideoChannelsUpdater;
import WidgetUtility.WidgetBuildController;

public class OpenVideoChannelsUpdaterActionListener implements ActionListener
{
	private JButtonArray
		ba;
	private FileSelection
		fs;
	private OpenVideoChannelsUpdater 
		ovcu;
	
	public OpenVideoChannelsUpdaterActionListener(JButtonArray ba, FileSelection fs)
	{
		this.ba = ba;
		this.fs = fs;
	}
	
	@Override
	public void actionPerformed(ActionEvent e) 
	{
		ArrayList<KeepSelection> kss = ba.getKeepSelection();
		Collections.sort(kss, new KeepSelection());
		ArrayList<JButtonLengthLimited> jblls = new ArrayList<JButtonLengthLimited>();
		for(KeepSelection ks : kss)
		{
			JButtonLengthLimited jbll = ks.getJButtonLengthLimited();
			jblls.add(jbll);
		}
		if(ovcu != null)
		{
			ovcu.rebuildCheckBoxPanel(jblls, kss);
			ovcu.setVisible(true);
//			ovcu.dispose();
		}
		else 
		{
			Runnable r = new Runnable() 
			{
				@Override
				public void run() 
				{
					if(ba.getVideoBookMarksDialog() == null || ba.getVideoBookMarksDialog().getFileSelection().isEmpty())
						return;
					ContainerLocationAndDimensionToString clds = new ContainerLocationAndDimensionToString(ba.getRootPane().getContentPane());
					WidgetBuildController.getInstance().newWidgetBuild();
					String[]
						args = new String [] 
					{
						"",
						ba.getVideoBookMarksDialog().getFileSelection().get(0).getPath(),
						"true",
						clds.toString()
					};
					ApplicationBuilder.setApplicationArgs(args);
					WidgetBuildController.getInstance().readProperties(fs.getRelativePath());
					WidgetBuildController.getInstance().generateGraphicalInterface(false);
					ovcu = (OpenVideoChannelsUpdater) WidgetBuildController.getInstance().getFrame();
					WidgetBuildController.setSelectionIndex(0);
//					ovcu = new OpenVideoChannelsUpdater(jblls, kss);
//					GraphicsUtil.rightEdgeTopWindow(ba.getRootPane().getParent(), ovcu);
				}
			};
			Thread t = new Thread(r);
			t.start();
		}
	}

}

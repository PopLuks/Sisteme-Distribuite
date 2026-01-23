package cs555.chord.transport;

import cs555.chord.node.Peer;
import cs555.chord.node.StoreData;
import java.util.Scanner;

public class CommandThread implements Runnable{
	private Scanner scanner = new Scanner(System.in);
	private volatile boolean done = false;
	private Peer peer;
	private StoreData storeData = new StoreData();
	private int m_whichThread = -1;
	
	public void setDone()
	{
		done = true;
	}
	
	public CommandThread(int whichThread, Peer peer)
	{
		m_whichThread = whichThread;
		this.peer = peer;
	}
	
	@Override
	public void run() {
		while(!done){
			if(m_whichThread == 0)
			{
				String command = scanner.nextLine();
				System.out.println("Command " + command);
				String[] token = command.split(" ");
				
				if(command.equals("ft"))
				{
					if(peer != null) peer.printFingerTable();
				}
				else if(command.equals("sn"))
				{
					if(peer != null) peer.printSuccessorNode();
				}
				else if(command.equals("pn"))
				{
					if(peer != null) peer.printPredecessorNode();
				}
				else if(command.equals("fl"))
				{
					if(peer != null) peer.printFileList();
				}
			}
			else if(m_whichThread == 1)
			{
				System.out.println("Enter File Name: ");
				String filePath = scanner.nextLine();
				System.out.println("Enter File ID: ");
				String fileID = scanner.nextLine();
				
				storeData.storeResource(filePath, fileID);
			}
		}
	}
}

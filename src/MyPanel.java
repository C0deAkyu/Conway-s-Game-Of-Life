import java.util.ArrayList;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;

public class MyPanel extends JPanel implements ActionListener{
	
	final int panelHeight = 1500;
	final int panelWidth = 1500;
	
	int genCount = 0;
	
	final int cellWidth = 5;
	
	final int totalCellHeight = panelHeight/cellWidth;
	final int totalCellWidth = panelWidth / cellWidth;
	
	final int delay = 3;
	Timer timer;
	
	ArrayList<Integer> xCoords = new ArrayList<Integer>();
	ArrayList<Integer> yCoords = new ArrayList<Integer>();
	
	boolean[][] cells = new boolean[totalCellHeight][totalCellWidth];
	
	int[][] noiseMap = new int[totalCellHeight][totalCellWidth];
	
	int density = 1;
	int itCount = 1;
	
	boolean run = true;
	
	JButton resetButton;
	
	MyPanel(){
		this.setPreferredSize(new Dimension(panelHeight, panelWidth));
		this.setLayout(null);
		timer = new Timer(delay, this);
		timer.start();
		
		resetButton = new JButton();
		resetButton.setBounds(750, 20, 100, 20);
		resetButton.addActionListener(this);
		resetButton.setText("RESET");
		
		this.add(resetButton);
		for(int i = 0; i < totalCellHeight; i++) {
			for(int j = 0; j < totalCellWidth; j++) {
				cells[i][j] = false;
			}
		}
		
		noiseMap = genNoiseMap(noiseMap, 20);
		
		
		for(int l = 0; l < totalCellHeight; l++) { // converting array to visual cell map
			for(int t = 0; t < totalCellWidth; t++) {
				if(noiseMap[l][t] == 1) {
					cells[l][t] = true;
				}
			}
		}

	}
	
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2d = (Graphics2D)g;
		
		
		for(int x = 0; x < panelWidth; x += cellWidth) {
			xCoords.add(x);
		}
		for(int y = 0; y < panelHeight; y += cellWidth) {
			yCoords.add(y);
		}
		
		
		noiseMap = genNewGeneration(noiseMap);
		//System.out.println("Generattion: " + genCount);
		for(int l = 0; l < totalCellHeight; l++) { // converting array to visual cell map
			for(int t = 0; t < totalCellWidth; t++) {
				if(noiseMap[l][t] == 1) {
					cells[l][t] = true;
				}
				else {
					cells[l][t] = false;
				}
				
			}
		}
		
		for(int i = 0; i < totalCellHeight; i++) {
			for(int j = 0; j < totalCellWidth; j++) {
				if(cells[i][j] == true) {
					g2d.drawRect(xCoords.get(i), yCoords.get(j), cellWidth, cellWidth);
					g2d.fillRect(xCoords.get(i), yCoords.get(j), cellWidth, cellWidth);
					//System.out.println((xCoords.get(i) + cellWidth) + " " + (yCoords.get(j) + cellWidth));
				}
			}
		}
		


	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if(e.getSource()==resetButton) {
			resetAutomata();
		}
		if(run)repaint();
		
	}
	
	public boolean isWithinBounds(int x, int y) { // bounds check
		return x>=0 && x < totalCellHeight && y >= 0 && y < totalCellWidth;
	}
	
	public int[][] genNoiseMap(int[][] noiseMap, int density) { // generating noiseMap Function based on density
		for(int i = 0; i < totalCellHeight; i++) {
			for(int j = 0; j < totalCellWidth; j++) {
				int randomNum = (int)(Math.random() * 101); // 0 to 100
				if(randomNum < density) {
					noiseMap[i][j] = 1;
				}
			}
		}
		
		return noiseMap;
	}
	
	public int[][] genNewGeneration(int[][] noiseMap) {
		genCount++;
		for (int c = 0; c < itCount; c++) {
		    int[][] tempGrid = new int[noiseMap.length][noiseMap[0].length];
		    
		    // Clone the array
		    for (int i = 0; i < noiseMap.length; i++) {
		        System.arraycopy(noiseMap[i], 0, tempGrid[i], 0, noiseMap[i].length);
		    }

		    for (int i = 0; i < totalCellHeight; i++) { // going through each cell
		        for (int j = 0; j < totalCellWidth; j++) {
		            int neighbourWallCount = 0;

		            for (int y = i - 1; y <= i + 1; y++) {
		                for (int k = j - 1; k <= j + 1; k++) {
		                    if (isWithinBounds(y, k)) {
		                        if (y != i || k != j) {
		                            if (noiseMap[y][k] == 1) {
		                                neighbourWallCount++;
		                            }
		                        }
		                    } else {
		                      //nothing for now
		                    }
		                }
		            }
		            if (noiseMap[i][j] == 1) {
		                // alive cell
		                if (neighbourWallCount < 2 || neighbourWallCount > 3) {
		                    tempGrid[i][j] = 0; // dies
		                } else {
		                    tempGrid[i][j] = 1; // lives
		                }
		            } else {
		                // dead cell
		                if (neighbourWallCount == 3) {
		                    tempGrid[i][j] = 1; // becomes alive
		                } else {
		                    tempGrid[i][j] = 0; // stays dead
		                }
		            }
		          
		        }
		    }
		    
		    for (int i = 0; i < noiseMap.length; i++) {
		        System.arraycopy(tempGrid[i], 0, noiseMap[i], 0, tempGrid[i].length);
		    }

		}
		return noiseMap;
	}
	
	public void resetAutomata() {
		System.out.println("RESET");
		run=false;
		for(int i = 0; i < totalCellWidth; i++) {
			for(int n=0; n < totalCellHeight; n++) {
				noiseMap[i][n] = 0;
			}
		}
		noiseMap = genNoiseMap(noiseMap, 20);

		run=true;

	}
	

}
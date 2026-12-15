package WidgetComponents;

import javax.swing.*;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;

import Graphics2D.ColorTemplate;
import Properties.LoggingMessages;
import WidgetComponentInterfaces.PostWidgetBuildProcessing;

import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ClipKey extends JFrame implements PostWidgetBuildProcessing
{
	private static final long serialVersionUID = 1L;
	
	private static int
		displayFontSize = 50,
		keyFontSize = 42;
	private static String
		systemFont = "Arial";
	
	private JTextField 
		displayField;
    private JPanel 
    	keyboardPanel;
    private JPanel []
    	rowPanel, 
    	rowPanelShift; 
    private JToggleButton 
    	shiftButton;
    private static Color
    	displayFieldBackground = null,
    	displayFieldForeground = null;
    private static final String 
    	BACKSPACE_TEXT = "BACKSPACE",
    	SHIFT_TEXT = "SHIFT",
    	SPACE_TEXT = "SPACE",
    	CLEAR_TEXT = "CLEAR";
    private static final String[][] 
    	rows = 
        {
            {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "="},
            {"q", "w", "e", "r", "t", "y", "u", "i", "o", "p", "[", "]", "\\"},
            {"a", "s", "d", "f", "g", "h", "j", "k", "l", ";", "'"},
            {"z", "x", "c", "v", "b", "n", "m", ",", ".", "/", SPACE_TEXT}
        },
        rowsShift = {
    		{"1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "_", "+"},
            {"Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P", "{", "}", "|"},
            {"A", "S", "D", "F", "G", "H", "J", "K", "L", ":", "\""},
            {"Z", "X", "C", "V", "B", "N", "M", "<", ">", "?", SPACE_TEXT}	
        };

    public ClipKey() 
    {
    	
    }
    
    public static void setDisplayFieldForeground(Color c)
    {
    	displayFieldForeground = c;
    }
    public static void setDisplayFieldBackground(Color c)
    {
    	displayFieldBackground = c;
    }
    public static void setDisplayFontSize(int fontSize)
    {
    	displayFontSize = fontSize;
    }
    public static void setKeyFontSize(int fontSize)
    {
    	keyFontSize = fontSize;
    }
    public static void setSystemFont(String font)
    {
    	systemFont = font;
    }
    
    private void buildWidgets() 
    {
        setTitle("Clip Key (type and paste from clipboard)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Text field to show typed output
        displayField = new JTextField();
        displayField.setFont(new Font(systemFont, Font.PLAIN, displayFontSize));
        displayField.setHorizontalAlignment(JTextField.CENTER);
        add(displayField, BorderLayout.NORTH);


        keyboardPanel = new JPanel(new GridLayout(rows.length, 1, 0, 0));

        shiftButton = new JToggleButton(SHIFT_TEXT);
        shiftButton.setFocusable(false); // Prevents buttons from stealing focus from text box
		shiftButton.setFont(new Font(systemFont, Font.BOLD, keyFontSize));
		shiftButton.addActionListener(new KeyPressListener(SHIFT_TEXT));
		
		JButton backSpaceButton = new JButton(BACKSPACE_TEXT);
		backSpaceButton.setFocusable(false); // Prevents buttons from stealing focus from text box
		backSpaceButton.setFont(new Font("Arial", Font.BOLD, keyFontSize));
		backSpaceButton.addActionListener(new KeyPressListener(BACKSPACE_TEXT));
		JButton clearButton = new JButton(CLEAR_TEXT);
		clearButton.setFocusable(false); // Prevents buttons from stealing focus from text box
		clearButton.setFont(new Font("Arial", Font.BOLD, keyFontSize));
		clearButton.addActionListener(new KeyPressListener(CLEAR_TEXT));
        
		rowPanel = new JPanel[rows.length];
        for (int i = 0; i < rows.length; i++) 
        {
        	String [] row = rows[i];
            rowPanel[i] = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            for (String key : row) 
            {
        		JButton button = new JButton(key);
        		button.setFocusable(false); // Prevents buttons from stealing focus from text box
        		button.setFont(new Font(systemFont, Font.BOLD, keyFontSize));
        		button.addActionListener(new KeyPressListener(key));
        		rowPanel[i].add(button);
            }
            keyboardPanel.add(rowPanel[i]);
        }
        
        rowPanelShift = new JPanel[rowsShift.length];
        for (int i = 0; i < rowsShift.length; i++) 
        {
        	String [] row = rowsShift[i];
            rowPanelShift[i] = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            for (String key : row) 
            {
        		JButton button = new JButton(key);
        		button.setFocusable(false); // Prevents buttons from stealing focus from text box
        		button.setFont(new Font(systemFont, Font.BOLD, keyFontSize));
        		button.addActionListener(new KeyPressListener(key));
        		rowPanelShift[i].add(button);
            }
        }

        JPanel innerKeyPanel = new JPanel();
        innerKeyPanel.setLayout(new BorderLayout());
        innerKeyPanel.add(keyboardPanel, BorderLayout.NORTH);
        add(keyboardPanel, BorderLayout.SOUTH);
        add(shiftButton, BorderLayout.WEST);
        JPanel eastPanel = new JPanel();
        eastPanel.setLayout(new FlowLayout());
        eastPanel.add(clearButton);
        eastPanel.add(backSpaceButton);
        add(eastPanel, BorderLayout.EAST);
        
        ColorTemplate.setBackgroundColorPanel(this, ColorTemplate.getPanelBackgroundColor());
		ColorTemplate.setBackgroundColorButtons(this, ColorTemplate.getButtonBackgroundColor());
		ColorTemplate.setForegroundColorButtons(this, ColorTemplate.getButtonForegroundColor());
		for (JPanel rps : rowPanelShift)ColorTemplate.setBackgroundColorButtons(rps, ColorTemplate.getButtonBackgroundColor());
		for (JPanel rps : rowPanelShift)ColorTemplate.setForegroundColorButtons(rps, ColorTemplate.getButtonForegroundColor());
		for (JPanel rps : rowPanelShift)ColorTemplate.setBackgroundColorPanel(rps, ColorTemplate.getPanelBackgroundColor());
		
		if(displayFieldBackground != null)
		{
			displayField.setBackground(displayFieldBackground);
		}
		if(displayFieldForeground != null)
		{
			displayField.setForeground(displayFieldForeground);
		}
		
		displayField.addCaretListener(new CaretListener() {
			@Override
			public void caretUpdate(CaretEvent e) {
				copyToClipboard(displayField.getText());
			}
		});
        
        setVisible(true);
    }
    
    private static void copyToClipboard(String text) 
    {
        StringSelection stringSelection = new StringSelection(text);
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(stringSelection, null);
    }

    private class KeyPressListener implements ActionListener 
    {
        private final String key;

        public KeyPressListener(String key) 
        {
            this.key = key;
        }

        @Override
        public void actionPerformed(ActionEvent e) 
        {
            String currentText = displayField.getText();

            switch (key) 
            {
                case BACKSPACE_TEXT:
                    if (!currentText.isEmpty()) 
                    {
                        displayField.setText(currentText.substring(0, currentText.length() - 1));
                    }
                    break;
                case SPACE_TEXT:
                    displayField.setText(currentText + " ");
                    break;
                case CLEAR_TEXT:
                	displayField.setText("");
                	break;
                case SHIFT_TEXT:
                    //adjust panel.
                	if(shiftButton.isSelected())
                	{
                		LoggingMessages.printOut("shift select");
                		for(JPanel rp : rowPanel) keyboardPanel.remove(rp);
                		for(JPanel rps : rowPanelShift) keyboardPanel.add(rps);
                	}
                	else
                	{
                		LoggingMessages.printOut("shift un-select");
                		for(JPanel rps : rowPanelShift) keyboardPanel.remove(rps);
                		for(JPanel rp : rowPanel) keyboardPanel.add(rp);
                	}
                	ClipKey.this.repaint();
                	ClipKey.this.validate();
                    break;
                default:
                    String charToAdd = key;
                    displayField.setText(currentText + charToAdd);
                    break;
            }
            
        }
    }

    public static void main(String[] args) 
    {
        SwingUtilities.invokeLater(ClipKey::new);
    }

	@Override
	public void postExecute() 
	{
		buildWidgets();
	}
}
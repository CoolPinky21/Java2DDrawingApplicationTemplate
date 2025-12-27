/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package java2ddrawingapplication;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Paint;
import java.awt.Point;
import java.awt.Stroke;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

/**
 *
 * @author acv
 */
public class DrawingApplicationFrame extends JFrame
{
    
    // Create the panels for the top of the application. One panel for each
    // line and one to contain both of those panels.
    private final JPanel firstLine;
    private final JPanel secondLine;
    private final JPanel bothPanel;
    
    // create the widgets for the firstLine Panel.
    private final JComboBox<String> shapeSelector;
    private final JButton firstColorButton;
    private final JButton secondColorButton;
    private final JButton undoButton;
    private final JButton clearButton;
    //create the widgets for the secondLine Panel.
    private final JCheckBox filledCheckBox;
    private final JCheckBox gradientCheckBox;
    private final JCheckBox dashedCheckBox;
    private final JSpinner lineWidthSpinner;
    private final JSpinner dashLengthSpinner;
    // Variables for drawPanel.
    private final JPanel drawPanel;
    private Color firstColor = Color.BLACK;
    private Color secondColor = Color.BLACK;
    private final ArrayList<MyShapes> shapesList = new ArrayList<>();
    private MyShapes currentShape;
    private Point startPoint;
    private Point endPoint;
    // add status label
    private JLabel statusLabel;
    // Constructor for DrawingApplicationFrame
    public DrawingApplicationFrame()
    {
        super("Java 2D Drawings");
        setLayout(new BorderLayout());
        bothPanel = new JPanel(new GridLayout(2, 1));
        firstLine = new JPanel(new FlowLayout());
        firstLine.setBackground(Color.CYAN);
        secondLine = new JPanel(new FlowLayout());
        secondLine.setBackground(Color.CYAN);
        drawPanel = new DrawPanel();
        drawPanel.setBackground(Color.WHITE);
        // add widgets to panels
        
        // firstLine widgets
        shapeSelector = new JComboBox<>(new String[]{"Line", "Rectangle", "Oval"});
        firstLine.add(shapeSelector);
        firstColorButton = new JButton("First Color");
        firstLine.add(firstColorButton);
        secondColorButton = new JButton("Second Color");
        firstLine.add(secondColorButton);
        undoButton = new JButton("Undo");
        firstLine.add(undoButton);
        clearButton = new JButton("Clear");
        firstLine.add(clearButton);

        // secondLine widgets
        filledCheckBox = new JCheckBox("Filled");
        secondLine.add(filledCheckBox);
        gradientCheckBox = new JCheckBox("Use Gradient");
        secondLine.add(gradientCheckBox);
        dashedCheckBox = new JCheckBox("Dashed");
        secondLine.add(dashedCheckBox);
        lineWidthSpinner = new JSpinner(new SpinnerNumberModel(4, 1, 99, 1));
        secondLine.add(new JLabel("Line Width:"));
        secondLine.add(lineWidthSpinner);
        dashLengthSpinner = new JSpinner(new SpinnerNumberModel(15, 1, 99, 1));
        secondLine.add(new JLabel("Dash Length:"));
        secondLine.add(dashLengthSpinner);
        // add top panel of two panels
        bothPanel.add(firstLine);
        bothPanel.add(secondLine);
        // add topPanel to North, drawPanel to Center, and statusLabel to South
        add(bothPanel, BorderLayout.NORTH);
        add(drawPanel, BorderLayout.CENTER);
        statusLabel = new JLabel();
        add(statusLabel, BorderLayout.SOUTH);
        //add listeners and event handlers
        firstColorButton.addActionListener(new firstColorButtonHandler());
        secondColorButton.addActionListener(new secondColorButtonHandler());
        undoButton.addActionListener(new undoButtonHandler());
        clearButton.addActionListener(new clearButtonHandler());
    }

    // Create event handlers, if needed
    private class firstColorButtonHandler implements ActionListener{
        @Override
        public void actionPerformed(ActionEvent event){
            firstColor = JColorChooser.showDialog(null, "Choose First Color", firstColor);
        }
    }
    private class secondColorButtonHandler implements ActionListener{
        @Override
        public void actionPerformed(ActionEvent event){
            secondColor = JColorChooser.showDialog(null, "Choose Second Color", secondColor);
        }
    }
    private class undoButtonHandler implements ActionListener{
        @Override
        public void actionPerformed(ActionEvent event){
            if(shapesList.size() > 0){
                shapesList.remove(shapesList.size() - 1);
            }
            repaint();
        }
    }
    private class clearButtonHandler implements ActionListener{
        @Override
        public void actionPerformed(ActionEvent event){
            shapesList.clear();
            repaint();
        }
    }
    // Create a private inner class for the DrawPanel.
    private class DrawPanel extends JPanel
    {

        public DrawPanel()
        {
            MouseHandler handler = new MouseHandler();
            addMouseListener(handler);
            addMouseMotionListener(handler);
        }

        @Override
        public void paintComponent(Graphics g)
        {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            //loop through and draw each shape in the shapes arraylist
            for(MyShapes shape:shapesList){
                shape.draw(g2d);
            }
            
            if(currentShape != null){
                currentShape.draw(g2d);
            }
        }


        private class MouseHandler extends MouseAdapter implements MouseMotionListener
        {

            @Override
            public void mousePressed(MouseEvent event)
            {
                startPoint = event.getPoint();
                endPoint = startPoint;
                Paint paint;
                if(gradientCheckBox.isSelected()){
                    paint = new GradientPaint(0,0, firstColor, 50, 50, secondColor, true);
                }else{
                    paint = firstColor;
                }
                int lineWidth = (Integer) lineWidthSpinner.getValue();
                float[] dashLength = {((Number) dashLengthSpinner.getValue()).floatValue()};
                Stroke stroke;
                if (dashedCheckBox.isSelected()){
                    stroke = new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10, dashLength, 0);
                }else{
                    stroke = new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
                }
                boolean filled = filledCheckBox.isSelected();
                String selectedShape = (String) shapeSelector.getSelectedItem();
                if (selectedShape.equals("Line")) {
                    currentShape = new MyLine(startPoint, endPoint, paint, stroke);
                } else if (selectedShape.equals("Rectangle")) {
                    currentShape = new MyRectangle(startPoint, endPoint, paint, stroke, filled);
                } else if (selectedShape.equals("Oval")) {
                    currentShape = new MyOval(startPoint, endPoint, paint, stroke, filled);
                }
            }

            @Override
            public void mouseReleased(MouseEvent event)
            {
                if(currentShape != null){
                    shapesList.add(currentShape);
                    currentShape = null;
                    repaint();
                }
            }

            @Override
            public void mouseDragged(MouseEvent event)
            {
                endPoint = event.getPoint();
                if (currentShape != null) {
                    currentShape.setEndPoint(endPoint);
                }
                repaint();
            }

            @Override
            public void mouseMoved(MouseEvent event)
            {
                statusLabel.setText("(" + event.getX() + "," + event.getY() + ")");
            }
        }

    }
}

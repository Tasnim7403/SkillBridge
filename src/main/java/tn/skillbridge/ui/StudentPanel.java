package tn.skillbridge.ui;

import tn.skillbridge.model.Student;
import tn.skillbridge.service.StudentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class StudentPanel extends ModulePanel {
    private final StudentService service = new StudentService();
    private final JTextField first = new JTextField(), last = new JTextField(), email = new JTextField();
    private final JTextField phone = new JTextField(), university = new JTextField();
    private final JTextArea bio = new JTextArea(3, 20);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID","First name","Last name","Email","Phone","University","Bio"},0) {
        public boolean isCellEditable(int r,int c){ return false; }
    };
    private final JTable table = new JTable(model);
    private int selectedId = -1;

    public StudentPanel() {
        super("Student management", "Create, edit, search and manage student profiles.");
        JPanel content = new JPanel(new BorderLayout(10,10));
        JPanel form = new JPanel(new GridLayout(0,2,8,6));
        addField(form,"First name",first); addField(form,"Last name",last);
        addField(form,"Email",email); addField(form,"Phone",phone);
        addField(form,"University",university); form.add(new JLabel("Bio")); form.add(new JScrollPane(bio));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add=new JButton("Add"), update=new JButton("Update"), delete=new JButton("Delete"),
                clear=new JButton("Clear"), refresh=new JButton("Refresh");
        actions.add(add); actions.add(update); actions.add(delete); actions.add(clear); actions.add(refresh);
        JPanel north=new JPanel(new BorderLayout()); north.add(form,BorderLayout.CENTER); north.add(actions,BorderLayout.SOUTH);
        content.add(north,BorderLayout.NORTH); content.add(new JScrollPane(table),BorderLayout.CENTER);
        add(content,BorderLayout.CENTER);
        add.addActionListener(e->run(()->{ service.addStudent(readStudent(0)); refresh(); clear(); }));
        update.addActionListener(e->run(()->{ if(selectedId<0) throw new IllegalArgumentException("Select a student first."); service.updateStudent(readStudent(selectedId)); refresh(); clear(); }));
        delete.addActionListener(e->deleteSelected());
        clear.addActionListener(e->clear()); refresh.addActionListener(e->refresh());
        table.getSelectionModel().addListSelectionListener(e->{ if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0) loadSelected(); });
        refresh();
    }
    private void addField(JPanel p,String label,JComponent field){p.add(new JLabel(label));p.add(field);}
    private Student readStudent(int id){return new Student(id,first.getText(),last.getText(),email.getText(),phone.getText(),university.getText(),bio.getText());}
    private void loadSelected(){
        int r=table.convertRowIndexToModel(table.getSelectedRow()); selectedId=(int)model.getValueAt(r,0);
        first.setText(String.valueOf(model.getValueAt(r,1))); last.setText(String.valueOf(model.getValueAt(r,2)));
        email.setText(String.valueOf(model.getValueAt(r,3))); phone.setText(String.valueOf(model.getValueAt(r,4)));
        university.setText(String.valueOf(model.getValueAt(r,5))); bio.setText(String.valueOf(model.getValueAt(r,6)));
    }
    private void deleteSelected(){
        if(selectedId<0){message("Select a student first.",JOptionPane.WARNING_MESSAGE);return;}
        if(JOptionPane.showConfirmDialog(this,"Delete this student? Related records may prevent deletion.","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        run(()->{service.deleteStudent(selectedId);refresh();clear();});
    }
    private void refresh(){
        try{model.setRowCount(0);for(Student s:service.getAllStudents())model.addRow(new Object[]{s.getId(),s.getFirstName(),s.getLastName(),s.getEmail(),s.getPhone(),s.getUniversity(),s.getBio()});}
        catch(Exception ex){message(ex.getMessage(),JOptionPane.ERROR_MESSAGE);}
    }
    private void clear(){selectedId=-1;table.clearSelection();first.setText("");last.setText("");email.setText("");phone.setText("");university.setText("");bio.setText("");}
    private void run(SqlTask task){try{task.run();}catch(Exception ex){message(ex.getMessage(),JOptionPane.ERROR_MESSAGE);}}
    private void message(String m,int type){JOptionPane.showMessageDialog(this,m,type==JOptionPane.ERROR_MESSAGE?"Error":"SkillBridge",type);}
    @FunctionalInterface private interface SqlTask{void run() throws Exception;}
}

package tn.skillbridge.ui;

import tn.skillbridge.dao.SkillDAO;
import tn.skillbridge.dao.StudentDAO;
import tn.skillbridge.model.*;
import tn.skillbridge.service.SkillRequestService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class RequestsPanel extends ModulePanel {
    private final SkillRequestService service=new SkillRequestService();
    private final StudentDAO studentDAO=new StudentDAO();
    private final SkillDAO skillDAO=new SkillDAO();
    private final JComboBox<Student> students=new JComboBox<>();
    private final JComboBox<Skill> skills=new JComboBox<>();
    private final JComboBox<String> status=new JComboBox<>(new String[]{"ACTIVE","INACTIVE"});
    private final JTextArea description=new JTextArea(3,20);
    private final JTextField search=new JTextField();
    private final DefaultTableModel model=new DefaultTableModel(new String[]{"ID","Student","Skill","Description","Status"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final JTable table=new JTable(model);
    private int selectedId=-1;

    public RequestsPanel(){
        super("Skill requests","Publish, edit, search and manage student skill requests.");
        JPanel content=new JPanel(new BorderLayout(8,8));
        JPanel form=new JPanel(new GridLayout(0,2,8,6));
        form.add(new JLabel("Student"));form.add(students);form.add(new JLabel("Skill"));form.add(skills);
        form.add(new JLabel("Description"));form.add(new JScrollPane(description));form.add(new JLabel("Status"));form.add(status);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add=new JButton("Publish"),update=new JButton("Update"),delete=new JButton("Delete"),clear=new JButton("Clear"),refresh=new JButton("Refresh"),find=new JButton("Search");
        actions.add(add);actions.add(update);actions.add(delete);actions.add(clear);actions.add(refresh);
        JPanel top=new JPanel(new BorderLayout());top.add(form,BorderLayout.CENTER);top.add(actions,BorderLayout.SOUTH);
        JPanel searchBar=new JPanel(new BorderLayout(5,5));searchBar.add(new JLabel("Search requests:"),BorderLayout.WEST);searchBar.add(search,BorderLayout.CENTER);searchBar.add(find,BorderLayout.EAST);
        content.add(top,BorderLayout.NORTH);content.add(new JScrollPane(table),BorderLayout.CENTER);content.add(searchBar,BorderLayout.SOUTH);add(content,BorderLayout.CENTER);
        add.addActionListener(e->run(()->{service.publishRequest(readRequest(0));refresh();clear();}));
        update.addActionListener(e->run(()->{if(selectedId<0)throw new IllegalArgumentException("Select a request first.");service.updateRequest(readRequest(selectedId));refresh();clear();}));
        delete.addActionListener(e->deleteSelected());clear.addActionListener(e->clear());refresh.addActionListener(e->refresh());find.addActionListener(e->search());
        table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0)loadSelected();});
        run(this::loadCombos);refresh();
    }
    private SkillRequest readRequest(int id){return new SkillRequest(id,(Student)students.getSelectedItem(),(Skill)skills.getSelectedItem(),description.getText(),(String)status.getSelectedItem());}
    private void loadCombos()throws Exception{
        students.removeAllItems();for(Student s:studentDAO.getAllStudents())students.addItem(s);
        skills.removeAllItems();for(Skill s:skillDAO.getAllSkills())skills.addItem(s);
    }
    private void loadSelected(){int r=table.convertRowIndexToModel(table.getSelectedRow());selectedId=(int)model.getValueAt(r,0);description.setText(String.valueOf(model.getValueAt(r,3)));status.setSelectedItem(model.getValueAt(r,4));selectStudent(String.valueOf(model.getValueAt(r,1)));selectSkill(String.valueOf(model.getValueAt(r,2)));}
    private void selectStudent(String name){for(int i=0;i<students.getItemCount();i++)if(students.getItemAt(i).getFullName().equals(name)){students.setSelectedIndex(i);break;}}
    private void selectSkill(String name){for(int i=0;i<skills.getItemCount();i++)if(skills.getItemAt(i).getName().equals(name)){skills.setSelectedIndex(i);break;}}
    private void deleteSelected(){if(selectedId<0){msg("Select a request first.",false);return;}if(JOptionPane.showConfirmDialog(this,"Delete this request? Existing sessions may prevent deletion.","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;run(()->{service.deleteRequest(selectedId);refresh();clear();});}
    private void search(){run(()->fill(service.searchRequests(search.getText())));}
    private void refresh(){run(()->{loadCombos();fill(service.getAllRequests());});}
    private void fill(java.util.List<SkillRequest> list){model.setRowCount(0);for(SkillRequest r:list)model.addRow(new Object[]{r.getId(),r.getStudent().getFullName(),r.getSkill().getName(),r.getDescription(),r.getStatus()});}
    private void clear(){selectedId=-1;table.clearSelection();description.setText("");status.setSelectedItem("ACTIVE");}
    private void run(Task t){try{t.run();}catch(Exception e){msg(e.getMessage(),true);}}
    private void msg(String s,boolean error){JOptionPane.showMessageDialog(this,s,error?"Error":"SkillBridge",error?JOptionPane.ERROR_MESSAGE:JOptionPane.INFORMATION_MESSAGE);}
    @FunctionalInterface private interface Task{void run()throws Exception;}
}

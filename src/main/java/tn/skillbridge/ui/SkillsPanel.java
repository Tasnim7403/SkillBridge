package tn.skillbridge.ui;

import tn.skillbridge.model.Skill;
import tn.skillbridge.service.SkillService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SkillsPanel extends ModulePanel {
    private final SkillService service = new SkillService();
    private final JTextField name = new JTextField(), search = new JTextField();
    private final JTextArea description = new JTextArea(3,20);
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID","Name","Description"},0){
        public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable table = new JTable(model);
    private int selectedId=-1;

    public SkillsPanel(){
        super("Skills management","Create and manage the skills available in SkillBridge.");
        JPanel content=new JPanel(new BorderLayout(8,8));
        JPanel form=new JPanel(new GridLayout(0,2,8,6));
        form.add(new JLabel("Skill name"));form.add(name);
        form.add(new JLabel("Description"));form.add(new JScrollPane(description));
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add=new JButton("Add"),update=new JButton("Update"),delete=new JButton("Delete"),clear=new JButton("Clear"),refresh=new JButton("Refresh"),find=new JButton("Search");
        actions.add(add);actions.add(update);actions.add(delete);actions.add(clear);actions.add(refresh);
        JPanel searchBar=new JPanel(new BorderLayout(5,5));searchBar.add(new JLabel("Search skills:"),BorderLayout.WEST);searchBar.add(search,BorderLayout.CENTER);searchBar.add(find,BorderLayout.EAST);
        JPanel north=new JPanel(new BorderLayout(5,5));north.add(form,BorderLayout.CENTER);north.add(actions,BorderLayout.SOUTH);
        content.add(north,BorderLayout.NORTH);content.add(new JScrollPane(table),BorderLayout.CENTER);content.add(searchBar,BorderLayout.SOUTH);add(content,BorderLayout.CENTER);
        add.addActionListener(e->run(()->{service.addSkill(new Skill(0,name.getText(),description.getText()));refresh();clear();}));
        update.addActionListener(e->run(()->{if(selectedId<0)throw new IllegalArgumentException("Select a skill first.");service.updateSkill(new Skill(selectedId,name.getText(),description.getText()));refresh();clear();}));
        delete.addActionListener(e->deleteSelected());clear.addActionListener(e->clear());refresh.addActionListener(e->refresh());find.addActionListener(e->search());
        table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0)loadSelected();});
        refresh();
    }
    private void loadSelected(){int r=table.convertRowIndexToModel(table.getSelectedRow());selectedId=(int)model.getValueAt(r,0);name.setText(String.valueOf(model.getValueAt(r,1)));description.setText(String.valueOf(model.getValueAt(r,2)));}
    private void deleteSelected(){if(selectedId<0){msg("Select a skill first.",false);return;}if(JOptionPane.showConfirmDialog(this,"Delete this skill? Offers or requests may prevent deletion.","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;run(()->{service.deleteSkill(selectedId);refresh();clear();});}
    private void search(){run(()->fill(service.searchSkills(search.getText())));}
    private void refresh(){run(()->fill(service.getAllSkills()));}
    private void fill(java.util.List<Skill> skills){model.setRowCount(0);for(Skill s:skills)model.addRow(new Object[]{s.getId(),s.getName(),s.getDescription()});}
    private void clear(){selectedId=-1;table.clearSelection();name.setText("");description.setText("");}
    private void run(Task t){try{t.run();}catch(Exception e){msg(e.getMessage(),true);}}
    private void msg(String s,boolean error){JOptionPane.showMessageDialog(this,s,error?"Error":"SkillBridge",error?JOptionPane.ERROR_MESSAGE:JOptionPane.INFORMATION_MESSAGE);}
    @FunctionalInterface private interface Task{void run()throws Exception;}
}


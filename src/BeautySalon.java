import javax.swing.*;
import java.awt.event.*;


public class BeautySalon {
    public static void main(String[] args) {

        JFrame frame = new JFrame("Beauty Salon");
        frame.setSize(600, 420);
        frame.setLayout(null);

        JLabel labelService = new JLabel("Choose service:");
        labelService.setBounds(30, 20, 200, 30);
        frame.add(labelService);

        String[] services = {"Haircut - 3000", "Manicure - 5000", "Makeup - 10000"};
        JComboBox combo = new JComboBox(services);
        combo.setBounds(30, 60, 150, 30);
        frame.add(combo);

        JLabel decoratorLabel = new JLabel("Available decorator: Coloring - 2000");
        decoratorLabel.setBounds(30, 100, 300, 30);
        frame.add(decoratorLabel);

        JCheckBox decoratorBox = new JCheckBox("Add decorator");
        decoratorBox.setBounds(30, 130, 200, 30);
        frame.add(decoratorBox);

        JLabel labelPayment = new JLabel("Choose payment:");
        labelPayment.setBounds(30, 170, 200, 30);
        frame.add(labelPayment);

        String[] payments = {"PayPal", "Credit Card", "Cash"};
        JComboBox comboPayment = new JComboBox(payments);
        comboPayment.setBounds(30, 200, 150, 30);
        frame.add(comboPayment);

        JLabel paymentInfoLabel = new JLabel("Enter info:");
        paymentInfoLabel.setBounds(30, 240, 200, 30);
        frame.add(paymentInfoLabel);

        JTextField paymentInfoField = new JTextField();
        paymentInfoField.setBounds(30, 270, 200, 30);
        frame.add(paymentInfoField);

        JButton bookButton = new JButton("Book & Pay");
        bookButton.setBounds(30, 310, 150, 30);
        frame.add(bookButton);

        JLabel resultLabel = new JLabel("");
        resultLabel.setBounds(30, 340, 400, 30);
        frame.add(resultLabel);

        JLabel revenueLabel = new JLabel("Total cost: 0");
        revenueLabel.setBounds(300, 20, 250, 30);
        frame.add(revenueLabel);

        ProcedureFactory factory = new SimpleProcedureFactory();
        BookingManager manager = new BookingManager();
        RevenueObserver observer = new RevenueObserver();
        manager.addObserver(observer);
        manager.addObserver(new LogObserver());

        combo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String s = (String) combo.getSelectedItem();
                decoratorBox.setSelected(false);
                if (s.equals("Haircut - 3000")) decoratorLabel.setText("Available decorator: Coloring - 2000");
                else if (s.equals("Manicure - 5000")) decoratorLabel.setText("Available decorator: Gel - 2000");
                else if (s.equals("Makeup - 10000")) decoratorLabel.setText("Available decorator: Fixator - 2000");
                else decoratorLabel.setText("Available decorator: None");
            }
        });

        bookButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {

                String s = (String) combo.getSelectedItem();
                Procedure procedure;
                procedure = factory.createProcedure(s);

                if (decoratorBox.isSelected()) {
                    if (s.equals("Haircut - 3000")) procedure = new HairCutwithColoring(procedure);
                    else if (s.equals("Manicure - 5000")) procedure = new ManicurewithGel(procedure);
                    else if (s.equals("Makeup - 10000")) procedure = new MakeupwithFixator(procedure);
                }

                ShoppingCart cart = new ShoppingCart();
                String pay = (String) comboPayment.getSelectedItem();
                String info = paymentInfoField.getText();

                if (pay.equals("PayPal")) {
                    if (info.isEmpty()) { resultLabel.setText("Enter PayPal email!"); return; }
                    cart.setStrategy(new PayPallPayment(info));
                } else if (pay.equals("Credit Card")) {
                    if (info.isEmpty()) { resultLabel.setText("Enter card number!"); return; }
                    try {
                        int num = Integer.parseInt(info);
                        cart.setStrategy(new CreditCardPayment(num));
                    } catch (Exception ex) {
                        resultLabel.setText("Invalid card number!");
                        return;
                    }
                } else if (pay.equals("Cash")) {
                    cart.setStrategy(new CashPayment());
                } else {
                    resultLabel.setText("Choose payment!");
                    return;
                }

                int cost = procedure.getCost();

                if (!cart.checkout(cost)) {
                    resultLabel.setText("Payment failed!");
                    return;
                }

                manager.bookProcedure(procedure);

                revenueLabel.setText("Total revenue: " + observer.getTotalRevenue());
                resultLabel.setText("Booked. Cost: " + cost);
                paymentInfoField.setText("");
            }
        });

        frame.setVisible(true);
    }
}


interface Procedure {
    void book();
    int getCost();
}

class SimpleHairCutProcedure implements Procedure {
    int cost = 3000;
    String description = "Simple Haircut";

    @Override
    public void book() {
        System.out.println("Booked: " + description);
    }

    @Override
    public int getCost() {
        return cost;
    }

    public void addCost(int extra) {
        cost += extra;
    }

    public void addDescription(String extra) {
        description += " + " + extra;
    }
}

abstract class HaircutDecorator implements Procedure {
    Procedure decoratedProcedure;

    public HaircutDecorator(Procedure decoratedProcedure) {
        this.decoratedProcedure = decoratedProcedure;
    }

    @Override
    public void book() {
        decoratedProcedure.book();
    }

    @Override
    public int getCost() {
        return decoratedProcedure.getCost();
    }
}

class HairCutwithColoring extends HaircutDecorator {
    HairCutwithColoring(Procedure procedure) {
        super(procedure);
        if (procedure instanceof SimpleHairCutProcedure hairCut) {
            hairCut.addCost(2000);
            hairCut.addDescription("Coloring");
        }
    }
}

class SimpleManicureProcedure implements Procedure {
    int cost = 5000;
    String description = "Simple Manicure";

    @Override
    public void book() {
        System.out.println("Booked: " + description);
    }

    @Override
    public int getCost() {
        return cost;
    }

    public void addCost(int extra) {
        cost += extra;
    }

    public void addDescription(String extra) {
        description += " + " + extra;
    }
}

abstract class ManicureDecorator implements Procedure {
    Procedure decoratedProcedure;

    public ManicureDecorator(Procedure decoratedProcedure) {
        this.decoratedProcedure = decoratedProcedure;
    }

    @Override
    public void book() {
        decoratedProcedure.book();
    }

    @Override
    public int getCost() {
        return decoratedProcedure.getCost();
    }
}

class ManicurewithGel extends ManicureDecorator {
    ManicurewithGel(Procedure procedure) {
        super(procedure);
        if (procedure instanceof SimpleManicureProcedure manicure) {
            manicure.addCost(2000);
            manicure.addDescription("Gel");
        }
    }
}



abstract class MakeupDecorator implements Procedure {
    Procedure decoratedProcedure;

    public MakeupDecorator(Procedure decoratedProcedure) {
        this.decoratedProcedure = decoratedProcedure;
    }

    @Override
    public void book() {
        decoratedProcedure.book();
    }

    @Override
    public int getCost() {
        return decoratedProcedure.getCost();
    }
}
class SimpleMakeUpProcedure implements Procedure {
    int cost = 10000;
    String description = "Simple Makeup";

    @Override
    public void book() {
        System.out.println("Booked: " + description);
    }

    @Override
    public int getCost() {
        return cost;
    }

    public void addCost(int extra) {
        cost += extra;
    }

    public void addDescription(String extra) {
        description += " + " + extra;
    }
}
class MakeupwithFixator extends MakeupDecorator {
    MakeupwithFixator(Procedure procedure) {
        super(procedure);
        if (procedure instanceof SimpleMakeUpProcedure makeup) {
            makeup.addCost(2000);
            makeup.addDescription("Fixator");
        }
    }
}



interface ProcedureFactory {
    Procedure createProcedure(String service);
}

class SimpleProcedureFactory implements ProcedureFactory {
    @Override
    public Procedure createProcedure(String service) {

        Procedure p;

        switch (service) {
            case "Haircut - 3000":
                p = new SimpleHairCutProcedure();
                break;

            case "Manicure - 5000":
                p = new SimpleManicureProcedure();
                break;

            case "Makeup - 10000":
                p = new SimpleMakeUpProcedure();
                break;

            default:
                throw new IllegalArgumentException("Unknown service: " + service);
        }

        return p;
    }
}



interface PaymentStrategy {
    boolean pay(int amount);
}

class PayPallPayment implements PaymentStrategy {
    String email;

    public PayPallPayment(String email) {
        this.email = email;
    }

    @Override
    public boolean pay(int amount) {
        System.out.println("Paid via PayPal: " + email + ". Amount: " + amount);
        return true;
    }
}

class CreditCardPayment implements PaymentStrategy {
    int number;

    public CreditCardPayment(int number) {
        this.number = number;
    }

    @Override
    public boolean pay(int amount) {
        System.out.println("Paid with card " + number + ". Amount: " + amount);
        return true;
    }
}

class CashPayment implements PaymentStrategy {
    @Override
    public boolean pay(int amount) {
        System.out.println("Paid with cash. Amount: " + amount);
        return true;
    }
}

class ShoppingCart {
    private PaymentStrategy strategy;

    public void setStrategy(PaymentStrategy strategy) {
        this.strategy = strategy;
    }

    public boolean checkout(int amount) {
        if (strategy == null) {
            System.out.println("Choose payment strategy!");
            return false;
        }
        return strategy.pay(amount);
    }
}



interface BookingObserver {
    void onBooked(Procedure procedure);
}

interface BookingSubject {
    void addObserver(BookingObserver observer);
    void removeObserver(BookingObserver observer);
    void notifyObservers(Procedure procedure);
}

class BookingManager implements BookingSubject {
    private BookingObserver[] observers = new BookingObserver[0];

    @Override
    public void addObserver(BookingObserver observer) {
        BookingObserver[] newArr = new BookingObserver[observers.length + 1];

        for (int i = 0; i < observers.length; i++) {
            newArr[i] = observers[i];
        }

        newArr[observers.length] = observer;

        observers = newArr;
    }

    @Override
    public void removeObserver(BookingObserver observer) {
        int count = 0;
        for (BookingObserver o : observers) {
            if (o != observer) count++;
        }

        BookingObserver[] newArr = new BookingObserver[count];


        int idx = 0;
        for (BookingObserver o : observers) {
            if (o != observer) {
                newArr[idx++] = o;
            }
        }

        observers = newArr;
    }

    @Override
    public void notifyObservers(Procedure procedure) {
        for (BookingObserver o : observers) {
            o.onBooked(procedure);
        }
    }

    public void bookProcedure(Procedure procedure) {
        procedure.book();
        notifyObservers(procedure);
    }
}


class RevenueObserver implements BookingObserver {
    private int totalRevenue = 0;

    @Override
    public void onBooked(Procedure procedure) {
        totalRevenue += procedure.getCost();
        System.out.println("Total revenue so far: " + totalRevenue);
    }

    public int getTotalRevenue() {
        return totalRevenue;
    }
}

class LogObserver implements BookingObserver {
    @Override
    public void onBooked(Procedure procedure) {
        System.out.println("Log: new procedure booked with cost " + procedure.getCost());
    }
}



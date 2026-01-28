/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.carrental.DAO;

import com.carrental.DTO.CarDTO;
import com.carrental.Database.ConnectionFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.Locale;
import java.util.Vector;

/**
 *
 * @author Elshaday
 */

// Data Access Object for Cars, Purchase, Stock and Sales
public class CarDAO {

    Connection conn = null;
    PreparedStatement prepStatement = null;
    PreparedStatement prepStatement2 = null;
    Statement statement = null;
    Statement statement2 = null;
    ResultSet resultSet = null;

    public CarDAO() {
        try {
            conn = new ConnectionFactory().getConn();
            statement = conn.createStatement();
            statement2 = conn.createStatement();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public ResultSet getSuppInfo() {
        try {
            String query = "SELECT * FROM suppliers";
            resultSet = statement.executeQuery(query);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return resultSet;
    }

    public ResultSet getCustInfo() {
        try {
            String query = "SELECT * FROM customers";
            resultSet = statement.executeQuery(query);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return resultSet;
    }

    public ResultSet getProdStock() {
        try {
            String query = "SELECT * FROM currentstock";
            resultSet = statement.executeQuery(query);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return resultSet;
    }

    public ResultSet getProdInfo() {
        try {
            String query = "SELECT * FROM cars";
            resultSet = statement.executeQuery(query);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return resultSet;
    }

    public Double getProdCost(String prodCode) {
        Double costPrice = null;
        try {
            String query = "SELECT costprice FROM cars WHERE carcode='" +prodCode+ "'";
            resultSet = statement.executeQuery(query);
            if (resultSet.next())
                costPrice = resultSet.getDouble("costprice");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return costPrice;
    }

    public Double getProdSell(String prodCode) {
        Double rentPrice = null;
        try {
            String query = "SELECT rentPrice FROM cars WHERE carcode='" +prodCode+ "'";
            resultSet = statement.executeQuery(query);
            if (resultSet.next())
                rentPrice = resultSet.getDouble("rentPrice");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rentPrice;
    }

    String suppCode;
    public String getSuppCode(String suppName) {
        try {
            String query = "SELECT suppliercode FROM suppliers WHERE fullname='" +suppName+ "'";
            resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                suppCode = resultSet.getString("suppliercode");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return suppCode;
    }

    String prodCode;
    public String getProdCode(String prodName) {
        try {
            String query = "SELECT carcode FROM cars WHERE carname='" +prodName+ "'";
            resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                suppCode = resultSet.getString("carcode");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return prodCode;
    }

    String custCode;
    public String getCustCode(String custName) {
        try {
            String query = "SELECT customercode FROM suppliers WHERE fullname='" +custName+ "'";
            resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                suppCode = resultSet.getString("customercode");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return custCode;
    }

    // Method to check for availability of stock in Inventory
    boolean flag = false;
    public boolean checkStock(String prodCode) {
        try {
            String query = "SELECT * FROM currentstock WHERE carcode='" +prodCode+ "'";
            resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                flag = true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return flag;
    }

    // Methods to add a new car
    public void addCarDAO(CarDTO carDTO) {
        try {
            String query = "SELECT * FROM cars WHERE carname='"
                    + carDTO.getProdName()
                    + "' AND costprice='"
                    + carDTO.getCostPrice()
                    + "' AND rentPrice='"
                    + carDTO.getSellPrice()
                    + "' AND brand='"
                    + carDTO.getBrand()
                    + "'";
            resultSet = statement.executeQuery(query);
            if (resultSet.next())
                JOptionPane.showMessageDialog(null, "Car has already been added.");
            else
                addFunction(carDTO);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void addFunction(CarDTO carDTO) {
        try {
            String query = "INSERT INTO cars VALUES(null,?,?,?,?,?,?,?,null)";
            prepStatement = (PreparedStatement) conn.prepareStatement(query);
            prepStatement.setString(1, carDTO.getProdCode());
            prepStatement.setString(2, carDTO.getProdName());
            prepStatement.setDouble(3, carDTO.getCostPrice());
            prepStatement.setDouble(4, carDTO.getSellPrice());
            
            prepStatement.setString(5, carDTO.getBrand());
            prepStatement.setString(5, carDTO.getMake());
            prepStatement.setString(6, carDTO.getModel());

            String query2 = "INSERT INTO currentstock VALUES(?,?)";
            prepStatement2 = conn.prepareStatement(query2);
            prepStatement2.setString(1, carDTO.getProdCode());
            prepStatement2.setInt(2, carDTO.getQuantity());

            prepStatement.executeUpdate();
            prepStatement2.executeUpdate();
            JOptionPane.showMessageDialog(null, "Car added and ready for sale.");
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
    }

    // Method to add a new purchase transaction
    public void addPurchaseDAO(CarDTO carDTO) {
        try {
            String query = "INSERT INTO purchaseinfo VALUES(null,?,?,?,?,?)";
            prepStatement = conn.prepareStatement(query);
            prepStatement.setString(1, carDTO.getSuppCode());
            prepStatement.setString(2, carDTO.getProdCode());
            prepStatement.setString(3, carDTO.getStartDate());
            prepStatement.setInt(4, carDTO.getQuantity());
            prepStatement.setDouble(5, carDTO.getTotalCost());

            prepStatement.executeUpdate();
            JOptionPane.showMessageDialog(null, "Purchase log added.");
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }

        String prodCode = carDTO.getProdCode();
        if(checkStock(prodCode)) {
            try {
                String query = "UPDATE currentstock SET quantity=quantity+? WHERE carcode=?";
                prepStatement = conn.prepareStatement(query);
                prepStatement.setInt(1, carDTO.getQuantity());
                prepStatement.setString(2, prodCode);

                prepStatement.executeUpdate();
            } catch (SQLException throwables) {
                throwables.printStackTrace();
            }
        }
        else if (!checkStock(prodCode)) {
            try {
                String query = "INSERT INTO currentstock VALUES(?,?)";
                prepStatement = (PreparedStatement) conn.prepareStatement(query);
                prepStatement.setString(1, carDTO.getProdCode());
                prepStatement.setInt(2, carDTO.getQuantity());

                prepStatement.executeUpdate();
            } catch (SQLException throwables) {
                throwables.printStackTrace();
            }
        }
        deleteStock();
    }

    // Method to update existing car details
    public void editProdDAO(CarDTO carDTO) {
        try {
            String query = "UPDATE cars SET carname=?,costprice=?,rentPrice=?,brand=?,make=?,model=? WHERE carcode=?";
            prepStatement = (PreparedStatement) conn.prepareStatement(query);
            prepStatement.setString(1, carDTO.getProdName());
            prepStatement.setDouble(2, carDTO.getCostPrice());
            prepStatement.setDouble(3, carDTO.getSellPrice());
            prepStatement.setString(4, carDTO.getBrand());
             prepStatement.setString(5, carDTO.getMake());
              prepStatement.setString(6, carDTO.getModel());
            prepStatement.setString(7, carDTO.getProdCode());

            String query2 = "UPDATE currentstock SET quantity=? WHERE carcode=?";
            prepStatement2 = conn.prepareStatement(query2);
            prepStatement2.setInt(1, carDTO.getQuantity());
            prepStatement2.setString(2, carDTO.getProdCode());

            prepStatement.executeUpdate();
            prepStatement2.executeUpdate();
            JOptionPane.showMessageDialog(null, "Car details updated.");
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
    }

    // Methods to handle updating of stocks in Inventory upon any transaction made
    public void editPurchaseStock(String code, int quantity) {
        try {
            String query = "SELECT * FROM currentstock WHERE carcode='" +code+ "'";
            resultSet = statement.executeQuery(query);
            if(resultSet.next()) {
                String query2 = "UPDATE currentstock SET quantity=quantity-? WHERE carcode=?";
                prepStatement = conn.prepareStatement(query2);
                prepStatement.setInt(1, quantity);
                prepStatement.setString(2, code);
                prepStatement.executeUpdate();
            }
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
    }
    public void editSoldStock(String code, int quantity) {
        try {
            String query = "SELECT * FROM currentstock WHERE carcode='" +code+ "'";
            resultSet = statement.executeQuery(query);
            if(resultSet.next()) {
                String query2 = "UPDATE currentstock SET quantity=quantity+? WHERE carcode=?";
                prepStatement = conn.prepareStatement(query2);
                prepStatement.setInt(1, quantity);
                prepStatement.setString(2, code);
                prepStatement.executeUpdate();
            }
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
    }
    public void deleteStock() {
        try {
            String query = "DELETE FROM currentstock WHERE carcode NOT IN(SELECT carcode FROM purchaseinfo)";
            String query2 = "DELETE FROM rental WHERE carcode NOT IN(SELECT carcode FROM cars)";
            statement.executeUpdate(query);
            statement.executeUpdate(query2);
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
    }

    // Method to permanently delete a car from inventory
    public void deleteCarDAO(String code) {
        try {
            String query = "DELETE FROM cars WHERE carcode=?";
            prepStatement = conn.prepareStatement(query);
            prepStatement.setString(1, code);

            String query2 = "DELETE FROM currentstock WHERE carcode=?";
            prepStatement2 = conn.prepareStatement(query2);
            prepStatement2.setString(1, code);

            prepStatement.executeUpdate();
            prepStatement2.executeUpdate();

            JOptionPane.showMessageDialog(null, "Car has been removed.");
        } catch (SQLException e){
            e.printStackTrace();
        }
        deleteStock();
    }

    public void deletePurchaseDAO(int ID){
        try {
            String query = "DELETE FROM purchaseinfo WHERE purchaseID=?";
            prepStatement = conn.prepareStatement(query);
            prepStatement.setInt(1, ID);
            prepStatement.executeUpdate();

            JOptionPane.showMessageDialog(null, "Transaction has been removed.");
        } catch (SQLException e){
            e.printStackTrace();
        }
        deleteStock();
    }

    public void deleteSaleDAO(int ID) {
        try {
            String query = "DELETE FROM rental WHERE rentid=?";
            prepStatement = conn.prepareStatement(query);
            prepStatement.setInt(1, ID);
            prepStatement.executeUpdate();

            JOptionPane.showMessageDialog(null, "Transaction has been removed.");
        } catch (SQLException e){
            e.printStackTrace();
        }
        deleteStock();
    }

    // Sales transaction handling
    public void rentCarDAO(CarDTO carDTO, String username) {
        int quantity = 0;
        String prodCode = null;
        try {
            String query = "SELECT * FROM currentstock WHERE carcode='" +carDTO.getProdCode()+ "'";
            resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                prodCode = resultSet.getString("carcode");
                quantity = resultSet.getInt("quantity");
            }
            if (carDTO.getQuantity()>quantity)
                JOptionPane.showMessageDialog(null, "Insufficient stock for this car.");
            else if (carDTO.getQuantity()<=0)
                JOptionPane.showMessageDialog(null, "Please enter a valid quantity");
            else {
                String stockQuery = "UPDATE currentstock SET quantity=quantity-'"
                        +carDTO.getQuantity()
                        +"' WHERE carcode='"
                        +carDTO.getProdCode()
                        +"'";
                String salesQuery = "INSERT INTO rental(startdate,enddate,carcode,customercode,quantity,revenue,rentedby)" +
                        "VALUES('"+carDTO.getStartDate()+"','"+carDTO.getEndDate()+"','"+carDTO.getProdCode()+"','"+carDTO.getCustCode()+
                        "','"+carDTO.getQuantity()+"','"+carDTO.getTotalRevenue()+"','"+username+"')";
                statement.executeUpdate(stockQuery);
                statement.executeUpdate(salesQuery);
                JOptionPane.showMessageDialog(null, "Car Rented.");
            }
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
    }
      public void bookCarDAO(CarDTO carDTO, String username) {
        int quantity = 0;
        String prodCode = null;
        try {
            String query = "SELECT * FROM currentstock WHERE carcode='" +carDTO.getProdCode()+ "'";
            resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                prodCode = resultSet.getString("carcode");
                quantity = resultSet.getInt("quantity");
            }
            if (carDTO.getQuantity()>quantity)
                JOptionPane.showMessageDialog(null, "Insufficient stock for this car.");
            else if (carDTO.getQuantity()<=0)
                JOptionPane.showMessageDialog(null, "Please enter a valid quantity");
            else {
               
                String salesQuery = "INSERT INTO book(startdate,enddate,carcode,customercode,quantity)" +
                        "VALUES('"+carDTO.getStartDate()+"','"+carDTO.getEndDate()+"','"+carDTO.getProdCode()+"','"+carDTO.getCustCode()+
                        "','"+carDTO.getQuantity()+"')";
              
                statement.executeUpdate(salesQuery);
                JOptionPane.showMessageDialog(null, "Car Booked.");
            }
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
    }

    // Cars data set retrieval for display
    public ResultSet getQueryResult() {
        try {
            String query = "SELECT carcode,carname,costprice,rentPrice,brand,make,model FROM cars ORDER BY cid";
            resultSet = statement.executeQuery(query);
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
        return resultSet;
    }

    // Purchase table data set retrieval
    public ResultSet getPurchaseInfo() {
        try {
            String query = "SELECT PurchaseID,purchaseinfo.CarCode,CarName,Quantity,Totalcost " +
                    "FROM purchaseinfo INNER JOIN cars " +
                    "ON cars.carcode=purchaseinfo.carcode ORDER BY purchaseid;";
            resultSet = statement.executeQuery(query);
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
        return resultSet;
    }

    // Stock table data set retrieval
    public ResultSet getCurrentStockInfo() {
        try {
            String query = """
                    SELECT currentstock.CarCode,cars.CarName,cars.make,
                    currentstock.Quantity,cars.CostPrice,cars.RentPrice
                    FROM currentstock INNER JOIN cars
                    ON currentstock.CarCode=cars.CarCode;
                    """;
            resultSet = statement.executeQuery(query);
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
        return resultSet;
    }

    // Sales table data set retrieval
    public ResultSet getBookInfo() {
        try {
            String query = """
                    SELECT bookid,book.carcode,carname,
                    book.quantity,book.startDate,book.endDate
                    FROM book INNER JOIN cars
                    ON book.carcode=cars.carcode
                   
                    """;
            resultSet = statement.executeQuery(query);
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
        return resultSet;
    }
      public ResultSet getRentInfo() {
        try {
            String query = """
                    SELECT rentid,rental.carcode,carname,
                    rental.quantity,revenue,users.name AS Rented_by
                    FROM rental INNER JOIN cars
                    ON rental.carcode=cars.carcode
                    INNER JOIN users
                    ON rental.rentedby=users.username;
                    """;
            resultSet = statement.executeQuery(query);
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
        return resultSet;
    }

    // Search method for cars
    public ResultSet getCarSearch(String text) {
        try {
            String query = "SELECT carcode,carname,costprice,rentPrice,brand,make,model FROM cars " +
                    "WHERE carcode LIKE '%"+text+"%' OR carname LIKE '%"+text+"%' OR brand LIKE '%"+text+"%'"
                    + "OR make LIKE '%"+text+"%' OR model LIKE '%"+text+"%'OR model LIKE '%"+text+"%'";
            resultSet = statement.executeQuery(query);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return resultSet;
    }

    public ResultSet getProdFromCode(String text) {
        try {
            String query = "SELECT carcode,carname,costprice,rentPrice,brand,make,model FROM cars " +
                    "WHERE carcode='" +text+ "' LIMIT 1";
            resultSet = statement.executeQuery(query);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return resultSet;
    }

    // Search method for sales
    public ResultSet getSalesSearch(String text) {
        try {
            String query = "SELECT rentid,rental.carcode,rental.startdate,"
                    + "rental.enddate,carname,\n" +
                    "                    rental.quantity,revenue,users.name AS Sold_by\n" +
                    "                    FROM rental INNER JOIN cars\n" +
                    "                    ON rental.carcode=cars.carcode\n" +
                    "                    INNER JOIN users\n" +
                    "                    ON rental.rentedby=users.username\n" +
                    "                    INNER JOIN customers\n" +
                    "                    ON customers.customercode=rental.customercode\n" +
                    "WHERE rental.carcode LIKE '%"+text+"%' OR carname LIKE '%"+text+"%' " +
                    "OR users.name LIKE '%"+text+"%' OR customers.fullname LIKE '%"+text+"%' ORDER BY rentid;";
            resultSet = statement.executeQuery(query);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return resultSet;
    }

    // Search method for purchase logs
    public ResultSet getPurchaseSearch(String text) {
        try {
            String query = "SELECT PurchaseID,purchaseinfo.carcode,cars.carname,quantity,totalcost " +
                    "FROM purchaseinfo INNER JOIN cars ON purchaseinfo.carcode=cars.carcode " +
                    "INNER JOIN suppliers ON purchaseinfo.suppliercode=suppliers.suppliercode" +
                    "WHERE PurchaseID LIKE '%"+text+"%' OR carcode LIKE '%"+text+"%' OR carname LIKE '%"+text+"%' " +
                    "OR suppliers.fullname LIKE '%"+text+"%' OR purchaseinfo.suppliercode LIKE '%"+text+"%' " +
                    "OR date LIKE '%"+text+"%' ORDER BY purchaseid";
            resultSet = statement.executeQuery(query);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return resultSet;
    }

    public ResultSet getProdName(String code) {
        try {
            String query = "SELECT carname FROM cars WHERE carcode='" +code+ "'";
            resultSet = statement.executeQuery(query);
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
        return resultSet;
    }

    public String getSuppName(int ID) {
        String name = null;
        try {
            String query = "SELECT fullname FROM suppliers " +
                    "INNER JOIN purchaseinfo ON suppliers.suppliercode=purchaseinfo.suppliercode " +
                    "WHERE purchaseid='" +ID+ "'";
            resultSet = statement.executeQuery(query);
            if (resultSet.next())
                name = resultSet.getString("fullname");
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
        return name;
    }

    public String getCustName(int ID) {
        String name = null;
        try {
            String query = "SELECT fullname FROM customers " +
                    "INNER JOIN rental ON customers.customercode=rental.customercode " +
                    "WHERE rentid='" +ID+ "'";
            resultSet = statement.executeQuery(query);
            if (resultSet.next())
                name = resultSet.getString("fullname");
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
        return name;
    }

    public String getPurchaseDate(int ID) {
        String date = null;
        try {
            String query = "SELECT date FROM purchaseinfo WHERE purchaseid='" +ID+ "'";
            resultSet = statement.executeQuery(query);
            if (resultSet.next())
                date = resultSet.getString("date");
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
        return date;
    }
    public String getSaleDate(int ID) {
        String date = null;
        try {
            String query = "SELECT date FROM rental WHERE rentid='" +ID+ "'";
            resultSet = statement.executeQuery(query);
            if (resultSet.next())
                date = resultSet.getString("date");
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
        return date;
    }


    // Method to display car-related data set in tabular form
    public DefaultTableModel buildTableModel(ResultSet resultSet) throws SQLException {
        ResultSetMetaData metaData = resultSet.getMetaData();
        Vector<String> columnNames = new Vector<String>();
        int colCount = metaData.getColumnCount();

        for (int col=1; col <= colCount; col++){
            columnNames.add(metaData.getColumnName(col).toUpperCase(Locale.ROOT));
        }

        Vector<Vector<Object>> data = new Vector<Vector<Object>>();
        while (resultSet.next()) {
            Vector<Object> vector = new Vector<Object>();
            for (int col=1; col<=colCount; col++) {
                vector.add(resultSet.getObject(col));
            }
            data.add(vector);
        }
        return new DefaultTableModel(data, columnNames);
    }






}

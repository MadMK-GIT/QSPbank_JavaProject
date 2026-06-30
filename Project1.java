package com.Project;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.util.Scanner;

public class Project1 {
	public static void main(String[] args) {
		Connection con=null;
		PreparedStatement pstmt3=null;
		PreparedStatement pstmt=null;
		PreparedStatement pstmt2=null;
		PreparedStatement pstmt4=null;
		ResultSet res=null;
		ResultSet res1=null;
		Scanner sc=null;
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			con=DriverManager.getConnection("jdbc:mysql://localhost:3306/stu?user=root&password=root");
			
			String Q="select * from banking where acc_no=? and pin=?";
			
			sc=new Scanner(System.in);
			System.out.println("-----------------Welcome to Qsp Bank-----------------");
			
			System.out.print("Enter Account Number :  ");
			int u_acc=sc.nextInt();
			
			System.out.print("Enter PIN :  ");
			int u_pin=sc.nextInt();
			
			pstmt = con.prepareStatement(Q);
			pstmt.setInt(1, u_acc);
			pstmt.setInt(2, u_pin);
			
			res = pstmt.executeQuery();
			
			
			if (res.next()) {
			    String u_name = res.getString("name");
			    int u_balance = res.getInt(4);
			
			System.out.println("Welcome "+u_name+" ! ! !");
			System.out.println("Your Balance is :  "+u_balance);
			System.out.println("-----------------------------------------------------");
			
			
			System.out.println("------------------Transfer Area---------------------");
			
			System.out.print("Enter the Benificiary Account Number :  ");
			int b_acc=sc.nextInt();
			System.out.print("Enter the Amount to Transfer :  ");
			int t_amt=sc.nextInt();
			
			con.setAutoCommit(false);
			Savepoint s=con.setSavepoint();
			
			String Q1="update banking set bal=bal-? where acc_no=?";
			
			pstmt2 = con.prepareStatement(Q1);
			pstmt2.setInt(1, t_amt);
			pstmt2.setInt(2, u_acc);
			pstmt2.executeUpdate();
			
			System.out.println(">---------Incomming Request-------------<");
			System.out.println(u_name+" Account Number  "+u_acc+"  wants to send Money");
			System.out.println("Type yes to Proceed");
			System.out.println("Type no to Cancel");
			
			String choice=sc.next();
			
			
			if(choice.equalsIgnoreCase("yes")) {
				pstmt3 = con.prepareStatement("update banking set bal=bal+? where acc_no=?");
				pstmt3.setInt(1, t_amt);
				pstmt3.setInt(2, b_acc);
				pstmt3.executeUpdate();
				
				pstmt4=con.prepareStatement("select * from banking where acc_no=?");
				pstmt4.setInt(1, b_acc);
				res1=pstmt4.executeQuery();
				
				res1.next();
				System.out.println(res1.getString(2)+"  "+"Updated Balance is "+res1.getInt(4));
				
			}else {
				con.rollback();
				
				pstmt4=con.prepareStatement("select * from banking where acc_no=?");
				pstmt4.setInt(1, b_acc);
				res1=pstmt4.executeQuery();
				
				res1.next();
				System.out.println(res1.getString(2)+"  "+"Existing Balance is "+res1.getInt(4));
				
				
			}
			

			}else {
				System.out.println("Invalid Credentials ! ! ! ");
				System.out.println("Try Again with Correct Credientials ......");
				
				
			}
			
			con.commit();
			
		
			
			
		} catch (Exception e) {
			e.printStackTrace();
		}finally {
			try {
				con.close();
				pstmt.close();
				pstmt2.close();
				pstmt3.close();
				pstmt4.close();
				res.close();
				res1.close();
				sc.close();
			} catch (Exception e) {
			}
		}
	}
}

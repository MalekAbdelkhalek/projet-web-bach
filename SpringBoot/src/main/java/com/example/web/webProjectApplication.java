package com.example.web;

import com.example.web.categoryConfig.Category;
import com.example.web.categoryConfig.CategoryService;
import com.example.web.email.EmailSender;
import com.example.web.expensesConfig.Expense;
import com.example.web.expensesConfig.ExpenseRepository;
import com.example.web.expensesConfig.ExpenseService;
import com.example.web.roleConfiguration.Role;
import com.example.web.userConfiguration.User;
import com.example.web.userConfiguration.UserService;
import com.example.web.userInfoConfiguration.UserInfo;
import com.example.web.userInfoConfiguration.UserInfoService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

@SpringBootApplication
@EnableScheduling
@ComponentScan("com.example.web") // Adjust the package name accordingly

public class webProjectApplication {

	public static void main(String[] args) {
		SpringApplication.run(webProjectApplication.class, args);
	}

	@Bean
	PasswordEncoder getBCryptPasswordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	CommandLineRunner run(UserService userService, UserInfoService userInfoService, CategoryService categoryService, ExpenseRepository expenseRepository) {
		return args -> {
			userService.saveUser(
					new User(null,
							"abdelkhalek.malek0000@gmail.com",
							"malek#123",
							Boolean.TRUE,
							new ArrayList<>()
					)
			);
			userService.saveRole(new Role(2L, "ROLE_USER"));
			userService.addRoleToUser("abdelkhalek.malek0000@gmail.com", "ROLE_USER");


			var userInfo = new UserInfo();
			userInfo.setId(UUID.randomUUID());
			userInfo.setFirstname("malek");
			userInfo.setLastname("abdelkhalek");;
			userInfo.setEmail("abdelkhalek.malek0000@gmail.com");
			Calendar calendarBirthday = Calendar.getInstance();
			calendarBirthday.set(2003, Calendar.FEBRUARY, 8);
			userInfo.setBirthdate(calendarBirthday.getTime());
			userInfo.setPhone("29107642");
			userInfo.setGender("Male");
			userInfo.setRegistrationdate(new Timestamp(System.currentTimeMillis()));

			userInfoService.addNewUserInfo(userInfo);
			/*emailSender.send(
					"abdelkhalek.malek0000@gmail.com",
					"test");*/
			/*var categoryA = new Category();
			categoryA.setCategory("mekla");
			categoryA.setSubcategory("Fast Food");
			categoryA.setId(UUID.randomUUID().getMostSignificantBits() & Long.MAX_VALUE);
			categoryA.setEmail("abdelkhalek.malek0000@gmail.com");
			var categoryB = new Category();
			categoryB.setCategory("mekla");
			categoryB.setSubcategory("3chewet");
			categoryB.setId(UUID.randomUUID().getMostSignificantBits() & Long.MAX_VALUE);
			categoryB.setEmail("abdelkhalek.malek0000@gmail.com");
			var categoryc = new Category();
			categoryc.setCategory("La3b");
			categoryc.setSubcategory("Video Games");
			categoryc.setId(UUID.randomUUID().getMostSignificantBits() & Long.MAX_VALUE);
			categoryc.setEmail("abdelkhalek.malek0000@gmail.com");
			var category = new Category();
			category.setCategory("La3b");
			category.setSubcategory("FootBall");
			category.setId(UUID.randomUUID().getMostSignificantBits() & Long.MAX_VALUE);
			category.setEmail("abdelkhalek.malek0000@gmail.com");
			var categoryD= new Category();
			categoryD.setCategory("Food");
			categoryD.setSubcategory("Hajokhra");
			categoryD.setId(UUID.randomUUID().getMostSignificantBits() & Long.MAX_VALUE);
			categoryD.setEmail("abdelkhalek.malek0000@gmail.com");
			categoryService.insertCat(category);
			categoryService.insertCat(categoryA);
			categoryService.insertCat(categoryB);
			categoryService.insertCat(categoryc);
			categoryService.insertCat(categoryD);*/
			var expense = new Expense();
			expense.setCategory("Food");
			expense.setSubcategory("Groceries");
			expense.setId(UUID.randomUUID());
			expense.setEmail("abdelkhalek.malek0000@gmail.com");
			expense.setAmount(450);
			Calendar calendar = Calendar.getInstance();
			calendar.set(2024, Calendar.DECEMBER, 1);
			expense.setAddingdate(calendar.getTime());
			var expense1 = new Expense();
			expense1.setCategory("Health");
			expense1.setSubcategory("Health insurance");
			expense1.setId(UUID.randomUUID());
			expense1.setEmail("abdelkhalek.malek0000@gmail.com");
			expense1.setAmount(600);
			Calendar calendar1 = Calendar.getInstance();
			calendar1.set(2024, Calendar.DECEMBER, 2);
			expense1.setAddingdate(calendar1.getTime());
			var expense2 = new Expense();
			expense2.setCategory("Transportation");
			expense2.setSubcategory("Fuel/Gas");
			expense2.setId(UUID.randomUUID());
			expense2.setEmail("abdelkhalek.malek0000@gmail.com");
			expense2.setAmount(240);
			Calendar calendar2 = Calendar.getInstance();
			calendar2.set(2024, Calendar.DECEMBER, 3);
			expense2.setAddingdate(calendar2.getTime());
			var expense3 = new Expense();
			expense3.setCategory("Travel");
			expense3.setSubcategory("Flights");
			expense3.setId(UUID.randomUUID());
			expense3.setEmail("abdelkhalek.malek0000@gmail.com");
			expense3.setAmount(1200);
			Calendar calendar3 = Calendar.getInstance();
			calendar3.set(2024, Calendar.DECEMBER, 4);
			expense3.setAddingdate(calendar3.getTime());
			var expense4 = new Expense();
			expense4.setCategory("Food");
			expense4.setSubcategory("Dining Out");
			expense4.setId(UUID.randomUUID());
			expense4.setEmail("abdelkhalek.malek0000@gmail.com");
			expense4.setAmount(200);
			Calendar calendar4 = Calendar.getInstance();
			calendar4.set(2024, Calendar.DECEMBER, 5);
			expense4.setAddingdate(calendar4.getTime());
			var expense5 = new Expense();
			expense5.setCategory("Personal Care");
			expense5.setSubcategory("Haircuts");
			expense5.setId(UUID.randomUUID());
			expense5.setEmail("abdelkhalek.malek0000@gmail.com");
			expense5.setAmount(120);
			Calendar calendar5 = Calendar.getInstance();
			calendar5.set(2024, Calendar.DECEMBER, 6);
			expense5.setAddingdate(calendar5.getTime());
			var expense6 = new Expense();
			expense6.setCategory("Debts");
			expense6.setSubcategory("Loans");
			expense6.setId(UUID.randomUUID());
			expense6.setEmail("abdelkhalek.malek0000@gmail.com");
			expense6.setAmount(2400);
			Calendar calendar6 = Calendar.getInstance();
			calendar6.set(2024, Calendar.DECEMBER, 7);
			expense6.setAddingdate(calendar6.getTime());
			var expense7 = new Expense();
			expense7.setCategory("Gifts/Donations");
			expense7.setSubcategory("Charity Donations");
			expense7.setId(UUID.randomUUID());
			expense7.setEmail("abdelkhalek.malek0000@gmail.com");
			expense7.setAmount(700);
			Calendar calendar7 = Calendar.getInstance();
			calendar7.set(2024, Calendar.DECEMBER, 8);
			expense7.setAddingdate(calendar7.getTime());
			var expense8 = new Expense();
			expense8.setCategory("Insurance");
			expense8.setSubcategory("Car Insurance");
			expense8.setId(UUID.randomUUID());
			expense8.setEmail("abdelkhalek.malek0000@gmail.com");
			expense8.setAmount(2400);
			Calendar calendar8 = Calendar.getInstance();
			calendar8.set(2022, Calendar.JANUARY, 4);
			expense8.setAddingdate(calendar8.getTime());
			var expense9 = new Expense();
			expense9.setCategory("Technology");
			expense9.setSubcategory("Software");
			expense9.setId(UUID.randomUUID());
			expense9.setEmail("abdelkhalek.malek0000@gmail.com");
			expense9.setAmount(4200);
			Calendar calendar9 = Calendar.getInstance();
			calendar9.set(2022, Calendar.JANUARY, 3);
			expense9.setAddingdate(calendar9.getTime());
			var expense10 = new Expense();
			expense10.setCategory("Clothing");
			expense10.setSubcategory("Shoes");
			expense10.setId(UUID.randomUUID());
			expense10.setEmail("abdelkhalek.malek0000@gmail.com");
			expense10.setAmount(200);
			Calendar calendar10 = Calendar.getInstance();
			calendar10.set(2022, Calendar.JANUARY, 2);
			expense10.setAddingdate(calendar10.getTime());
			var expense11 = new Expense();
			expense11.setCategory("Clothing");
			expense11.setSubcategory("Shoes");
			expense11.setId(UUID.randomUUID());
			expense11.setEmail("abdelkhalek.malek0000@gmail.com");
			expense11.setAmount(350);
			Calendar calendar11 = Calendar.getInstance();
			calendar11.set(2022, Calendar.JANUARY, 1);
			expense11.setAddingdate(calendar11.getTime());
			var expense12 = new Expense();
			expense12.setCategory("Clothing");
			expense12.setSubcategory("Accessories");
			expense12.setId(UUID.randomUUID());
			expense12.setEmail("abdelkhalek.malek0000@gmail.com");
			expense12.setAmount(250);
			Calendar calendar12 = Calendar.getInstance();
			calendar12.set(2024, Calendar.AUGUST, 1);
			expense12.setAddingdate(calendar12.getTime());
			var expense13 = new Expense();
			expense13.setCategory("Travel");
			expense13.setSubcategory("Flights");
			expense13.setId(UUID.randomUUID());
			expense13.setEmail("abdelkhalek.malek0000@gmail.com");
			expense13.setAmount(1200);
			Calendar calendar13 = Calendar.getInstance();
			calendar13.set(2024, Calendar.AUGUST, 2);
			expense13.setAddingdate(calendar13.getTime());
			var expense14 = new Expense();
			expense14.setCategory("Personal Care");
			expense14.setSubcategory("Haircuts");
			expense14.setId(UUID.randomUUID());
			expense14.setEmail("abdelkhalek.malek0000@gmail.com");
			expense14.setAmount(150);
			Calendar calendar14 = Calendar.getInstance();
			calendar14.set(2024, Calendar.AUGUST, 3);
			expense14.setAddingdate(calendar14.getTime());
			var expense15 = new Expense();
			expense15.setCategory("Gifts/Donations");
			expense15.setSubcategory("Birthday Gifts");
			expense15.setId(UUID.randomUUID());
			expense15.setEmail("abdelkhalek.malek0000@gmail.com");
			expense15.setAmount(300);
			Calendar calendar15 = Calendar.getInstance();
			calendar15.set(2024, Calendar.AUGUST, 4);
			expense15.setAddingdate(calendar15.getTime());
			var expense16 = new Expense();
			expense16.setCategory("Personal Care");
			expense16.setSubcategory("Haircuts");
			expense16.setId(UUID.randomUUID());
			expense16.setEmail("abdelkhalek.malek0000@gmail.com");
			expense16.setAmount(150);
			Calendar calendar16 = Calendar.getInstance();
			calendar16.set(2024, Calendar.AUGUST, 5);
			expense16.setAddingdate(calendar16.getTime());
			var expense17 = new Expense();
			expense17.setCategory("Technology");
			expense17.setSubcategory("Software");
			expense17.setId(UUID.randomUUID());
			expense17.setEmail("abdelkhalek.malek0000@gmail.com");
			expense17.setAmount(750);
			Calendar calendar17 = Calendar.getInstance();
			calendar17.set(2024, Calendar.AUGUST, 6);
			expense17.setAddingdate(calendar17.getTime());
			var expense18 = new Expense();
			expense18.setCategory("Savings");
			expense18.setSubcategory("Emergency Fund");
			expense18.setId(UUID.randomUUID());
			expense18.setEmail("abdelkhalek.malek0000@gmail.com");
			expense18.setAmount(2000);
			Calendar calendar18 = Calendar.getInstance();
			calendar18.set(2024, Calendar.AUGUST, 7);
			expense18.setAddingdate(calendar18.getTime());
			var expense19 = new Expense();
			expense19.setCategory("Food");
			expense19.setSubcategory("Dining Out");
			expense19.setId(UUID.randomUUID());
			expense19.setEmail("abdelkhalek.malek0000@gmail.com");
			expense19.setAmount(300);
			Calendar calendar19 = Calendar.getInstance();
			calendar19.set(2024, Calendar.AUGUST, 8);
			expense19.setAddingdate(calendar19.getTime());
			
			expenseRepository.insertExpenseToul(expense);
			expenseRepository.insertExpenseToul(expense1);
			expenseRepository.insertExpenseToul(expense2);
			expenseRepository.insertExpenseToul(expense3);
			expenseRepository.insertExpenseToul(expense4);
			expenseRepository.insertExpenseToul(expense5);
			expenseRepository.insertExpenseToul(expense6);
			expenseRepository.insertExpenseToul(expense7);
			expenseRepository.insertExpenseToul(expense8);
			expenseRepository.insertExpenseToul(expense9);
			expenseRepository.insertExpenseToul(expense10);
			expenseRepository.insertExpenseToul(expense11);
			expenseRepository.insertExpenseToul(expense12);
			expenseRepository.insertExpenseToul(expense13);
			expenseRepository.insertExpenseToul(expense14);
			expenseRepository.insertExpenseToul(expense15);
			expenseRepository.insertExpenseToul(expense16);
			expenseRepository.insertExpenseToul(expense17);
			expenseRepository.insertExpenseToul(expense18);
			expenseRepository.insertExpenseToul(expense19);

		};
	}
}

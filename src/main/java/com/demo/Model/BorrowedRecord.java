package com.demo.Model;


import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "BorrpwedRecord")
public class BorrowedRecord {
		@Id
		@GeneratedValue(strategy = GenerationType.AUTO)
	    Long recordId; 
		
		@Column(name = "bookId")
	    String bookId;
		
		@Column(name="memberId")
	    String memberId;
		
		@Column(name="borrowDate")
	    LocalDateTime borrowDate;
		
		@Column(name="dueDate")
	    LocalDateTime dueDate;
		
		@Column(name="returnDate")
	    LocalDateTime returnDate;
		
		@Column(name="fineAmount")
	    double fineAmount;
		
		@PrePersist
		protected void onCreate() {
			borrowDate = LocalDateTime.now();
		}

		public Long getRecordId() {
			return recordId;
		}

		public void setRecordId(Long recordId) {
			this.recordId = recordId;
		}

		public String getBookId() {
			return bookId;
		}

		public void setBookId(String bookId) {
			this.bookId = bookId;
		}

		public String getMemberId() {
			return memberId;
		}

		public void setMemberId(String memberId) {
			this.memberId = memberId;
		}

		public LocalDateTime getBorrowDate() {
			return borrowDate;
		}

		public void setBorrowDate(LocalDateTime borrowDate) {
			this.borrowDate = borrowDate;
		}

		public double getFineAmount() {
			return fineAmount;
		}

		public void setFineAmount(double fineAmount) {
			this.fineAmount = fineAmount;
		}

		public LocalDateTime getDueDate() {
			return dueDate;
		}

		public void setDueDate(LocalDateTime dueDate) {
			this.dueDate = dueDate;
		}

		public LocalDateTime getReturnDate() {
			return returnDate;
		}

		public void setReturnDate(LocalDateTime returnDate) {
			this.returnDate = returnDate;
		}
		
		
		
		

}

# Multi-Dialect SQL Optimization Knowledge Base & Best Practices
> Tài liệu chuẩn hóa dùng làm nguồn RAG (Knowledge Base) cho AI phân tích và tối ưu hóa câu lệnh SQL đa nền tảng (PostgreSQL, MySQL, MS SQL, Oracle).

---

## 1. POSTGRESQL OPTIMIZATION KNOWLEDGE BASE
* **Official Documentation Hub:** [PostgreSQL Performance Tips](https://www.postgresql.org/docs/current/performance-tips.html)
* **Execution Plan Guide:** [Using EXPLAIN](https://www.postgresql.org/docs/current/using-explain.html)

### Core Rules & Best Practices:
* **Indexing:** Ưu tiên sử dụng B-Tree cho các phép so sánh thông thường. Sử dụng **GIN Index** cho các cột kiểu `JSONB` hoặc Full-Text Search.
* **Functional Indexes:** Tránh bọc hàm ở vế trái điều kiện (`WHERE LOWER(email) = ...`). Nếu bắt buộc, hãy tạo Functional Index tương ứng.
* **CTE Optimization:** Từ PostgreSQL 12+, các CTE mặc định sẽ được tối ưu gộp (inlined) vào câu lệnh chính trừ khi có từ khóa `MATERIALIZED`.
* **Pagination:** Tránh dùng `OFFSET` sâu cho dữ liệu lớn, ưu tiên dùng **Keyset Pagination** (`WHERE id > last_seen_id LIMIT N`).

---

## 2. MYSQL OPTIMIZATION KNOWLEDGE BASE
* **Official Documentation Hub:** [MySQL 8.0 Optimization](https://dev.mysql.com/doc/refman/8.0/en/optimization.html)
* **Execution Plan Guide:** [MySQL EXPLAIN Output Format](https://dev.mysql.com/doc/refman/8.0/en/explain-output.html)

### Core Rules & Best Practices:
* **Storage Engine:** Mặc định sử dụng **InnoDB**. Đảm bảo các bảng có khóa chính dạng tự tăng hoặc UUID dạng phân cấp (Ordered UUID) để tránh phân mảnh Index.
* **Index Condition Pushdown (ICP):** Tận dụng tối đa khả năng lọc dữ liệu trực tiếp tại Storage Engine layer trước khi trả về Server layer.
* **JOIN Order:** MySQL Optimizer tự động tối ưu thứ tự join, nhưng với các câu lệnh phức tạp, cần chú ý cấu trúc `STRAIGHT_JOIN` nếu Optimizer chọn sai đường đi.
* **Char/Varchar Comparison:** Tránh so sánh ngầm giữa các kiểu dữ liệu khác `utf8mb4` gây mất hiệu lực index.

---

## 3. MS SQL SERVER (T-SQL) OPTIMIZATION KNOWLEDGE BASE
* **Official Documentation Hub:** [SQL Server Performance Center](https://learn.microsoft.com/en-us/sql/relational-databases/performance/performance-center)
* **Execution Plan Guide:** [Display Estimated Execution Plans](https://learn.microsoft.com/en-us/sql/relational-databases/performance/display-the-actual-execution-plan)

### Core Rules & Best Practices:
* **Clustered vs Non-Clustered Index:** Mỗi bảng chỉ có 1 Clustered Index (thường là Khóa chính). Các Non-Clustered Index sẽ tự động bao gồm Clustered Key ở lá, cần lưu ý độ lớn của khóa.
* **Parameter Sniffing:** Khi gặp lỗi hiệu năng do biến truyền vào (Parameter Sniffing), sử dụng `OPTION (RECOMPILE)` hoặc `OPTIMIZE FOR` một cách hợp lý.
* **Window Functions:** Tận dụng mạnh mẽ các hàm cửa sổ (`ROW_NUMBER()`, `PARTITION BY`) vì T-SQL tối ưu hóa các hàm này rất tốt thông qua Operator `Segment` và `Sequence Project`.
* **EXISTS vs IN:** Ưu tiên dùng `EXISTS (SELECT 1 ...)` thay vì `IN` khi xử lý tập dữ liệu lớn có khả năng chứa giá trị `NULL`.

---

## 4. ORACLE DATABASE OPTIMIZATION KNOWLEDGE BASE
* **Official Documentation Hub:** [Oracle Database 19c Performance Tuning Guide](https://docs.oracle.com/en/database/oracle/oracle-database/19/tgsql/)
* **Execution Plan Guide:** [Displaying Execution Plans](https://docs.oracle.com/en/database/oracle/oracle-database/19/tgsql/interpreting-execution-plans.html)

### Core Rules & Best Practices:
* **Cost-Based Optimizer (CBO):** Đảm bảo thống kê dữ liệu (`DBMS_STATS.GATHER_TABLE_STATS`) luôn được cập nhật định kỳ để CBO đưa ra kế hoạch thực thi chuẩn xác nhất.
* **Bind Variables:** Luôn sử dụng biến liên kết (Bind Variables) thay vì nối chuỗi SQL trực tiếp để tận dụng Shared Pool, tránh tình trạng Hard Parsing liên tục gây nghẽn CPU.
* **Partitioning:** Với các bảng hàng chục triệu dòng, bắt buộc phải áp dụng Range hoặc Hash Partitioning để cải thiện tốc độ quét dữ liệu (`Partition Pruning`).

---

## 5. CROSS-DIALECT GENERAL ANTI-PATTERNS (Lỗi chung cần tránh)
1. **Tuyệt đối tránh `SELECT *`:** Làm tăng I/O đĩa, vô hiệu hóa các tối ưu hóa dạng *Covering Index* (Index chứa toàn bộ cột cần lấy).
2. **Lạm dụng Subquery không tương quan (Uncorrelated Subqueries):** Nên chuyển thành `JOIN` hoặc sử dụng CTE để mã nguồn dễ đọc và dễ tối ưu hóa hơn.
3. **Sử dụng `OR` trải rộng trên nhiều cột khác nhau:** Dễ dẫn đến hiện tượng quét toàn bảng (Full Table Scan), nên tách thành các câu lệnh `UNION ALL` nếu các cột đều có Index riêng biệt.
4. **Tránh chuyển đổi kiểu dữ liệu ngầm định (Implicit Type Conversions):** Đảm bảo kiểu dữ liệu của cột và giá trị so sánh khớp nhau để tránh việc cơ sở dữ liệu phải thực hiện chuyển đổi kiểu ngầm định, điều này có thể bỏ qua Index và làm giảm hiệu năng.
5. **Tránh sử dụng hàm trên cột có Index trong mệnh đề WHERE:** Việc áp dụng hàm trên cột có Index có thể làm Index trở nên vô hiệu. Thay vào đó, hãy viết lại truy vấn để cơ sở dữ liệu có thể tận dụng Index một cách hiệu quả.
6. **Cẩn thận với so sánh `NULL`:** Các cơ sở dữ liệu khác nhau xử lý giá trị `NULL` khác nhau trong các phép so sánh và JOIN. Đảm bảo truy vấn của bạn tính đến ngữ nghĩa `NULL` để tránh quét toàn bảng không mong muốn hoặc kết quả sai.
7. **Tránh lạm dụng DISTINCT:** Mặc dù `DISTINCT` có thể loại bỏ các dòng trùng lặp, nhưng nó thường kích hoạt các thao tác sắp xếp hoặc băm bổ sung. Sử dụng một cách thận trọng và cân nhắc các thiết kế truy vấn thay thế để đạt được kết quả tương tự một cách hiệu quả hơn.
8. **Chú ý đến loại JOIN:** Các loại JOIN khác nhau (`INNER JOIN`, `LEFT JOIN`, `RIGHT JOIN`, `FULL JOIN`) có các tác động hiệu năng khác nhau. Chọn loại JOIN phù hợp nhất với dữ liệu và yêu cầu truy vấn của bạn để giảm thiểu xử lý dữ liệu không cần thiết.
9. **Tận dụng Index một cách hiệu quả:** Đảm bảo rằng truy vấn của bạn được thiết kế để tận dụng các Index hiện có. Tránh các mẫu ngăn cản việc sử dụng Index, chẳng hạn như ký tự đại diện ở đầu trong các mệnh đề `LIKE` hoặc các biểu thức không sargable.
10. **Theo dõi và phân tích Execution Plan:** Thường xuyên xem xét Execution Plan để hiểu cách cơ sở dữ liệu thực thi truy vấn của bạn. Tìm các nút thắt tiềm ẩn, chẳng hạn như quét toàn bảng hoặc các phép JOIN tốn kém, và điều chỉnh truy vấn hoặc chiến lược lập chỉ mục của bạn cho phù hợp.
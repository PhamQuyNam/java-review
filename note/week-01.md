# WEEK1-DAY1
lệnh   | Các goal đã chạy theo thứ tự| File hoặc thư mục sinh ra.
| --- | --- | --- |
mvn clean| clean | Xóa folder target
mvn compile| resource -> compile |tạo ra các file có trong folder target\classes
mvn test | resources -> compile -> testResources -> testCompile -> test| tạo ra các file trong folder target\test-classes
mvn package|resources -> compile -> testResources -> testCompile -> test -> jar| tạo ra file java-review-1.0-SNAPSHOT.jar

---

# WEEK1-DAY2
## Phần B: Phân biệt Phase và Goal

### Câu 1: Khác nhau giữa chạy một Phase (`mvn test`) và chạy một Goal (`mvn surefire:test`)
* **Chạy Phase (`mvn test`):** Maven thực thi theo quy trình tích lũy, tự động chạy toàn bộ các phase đứng trước nó trong Default Lifecycle (`validate` → `compile` → `test-compile` → `test`). Điều này đảm bảo source code và test code được biên dịch mới nhất trước khi chạy test.
* **Chạy Goal (`mvn surefire:test`):** Chỉ thực thi duy nhất goal đó một cách độc lập. Maven **không** tự động compile lại code; nếu thư mục `target/classes` hoặc `target/test-classes` chưa có hoặc code chưa cập nhật, lệnh có thể báo lỗi hoặc test trên file `.class` cũ.


## Phần C: Dependency bắc cầu & Quy tắc "Gần gốc nhất thắng"

### 1. Hai quy tắc giải quyết xung đột (Dependency Mediation)
Khi xảy ra xung đột phiên bản giữa các dependency, Maven áp dụng theo thứ tự ưu tiên:
1. **Nearest-Wins (Gần gốc nhất thắng - Ưu tiên cao nhất):** Dependency nào có độ sâu nhỏ hơn (gần file `pom.xml` gốc hơn trong cây dependency tree) sẽ **luôn thắng**, bất kể phiên bản cao hay thấp, khai báo trước hay sau.
2. **First-Declaration-Wins (Khai báo trước thắng - Quy tắc phụ):** Chỉ áp dụng khi các dependency xung đột nằm ở **cùng một độ sâu**. Nhánh nào được khai báo trước trong `pom.xml` thì phiên bản của nhánh đó sẽ được chọn.

### 2. Khi nào cần dùng `<exclusion>`?
* Sử dụng thẻ `<exclusion>` khi muốn **loại bỏ hoàn toàn** một dependency bắc cầu (transitive dependency) không mong muốn (ví dụ: thư viện dính lỗi bảo mật CVE, thư viện quá nặng không dùng tới, hoặc xung đột trùng lặp class do khác `groupId:artifactId` như trong hệ thống Logging).


## Các câu hỏi mở rộng

### Câu 2: Vì sao bản `checker-qual` khai báo trực tiếp lại thắng bản do `guava` kéo theo?
* **Giải thích:**
    * Bản `checker-qual` khai báo trực tiếp trong `pom.xml` là **Direct Dependency** (độ sâu = 1).
    * Bản `checker-qual` do `guava` kéo theo là **Transitive Dependency** (độ sâu = 2).
    * Theo quy tắc **Nearest-Wins** (độ sâu 1 < độ sâu 2), bản `checker-qual` khai báo trực tiếp luôn được Maven chọn mà không bắt buộc phải dùng `<exclusion>`.

### Câu 3: `mvn install` khác `npm install` ở điểm nào?
* **`npm install` (Node.js):** Cài đặt các package từ registry bên ngoài **vào** thư mục cục bộ của dự án (`node_modules/`).
* **`mvn install` (Maven):** Đóng gói sản phẩm của chính dự án này (`.jar` / `.war`) và đem cài **vào** kho lưu trữ dùng chung trên máy tính cá nhân (`~/.m2/repository`) để các dự án khác trên cùng máy có thể sử dụng làm dependency.

---
# Week1-day3: Maven thực hành và vòng đợi Junit

## Phần A: Scope **provide** bằng thực nghiệm
* Scope **Test** không có mặt lúc biên dịch code chính
* Scope **Provided** có mặt lúc biên dịch code chính 

## Phần B : Vòng đời Junit

### 1. vì sao @BeforeAll mặc định phải là static?
* Vì ở chế độ mặc định (PER_METHOD), JUnit chưa khởi tạo bất kỳ instance (đối tượng) nào của class khi bắt đầu chạy. Trong Java, để gọi được một phương thức mà không cần tạo đối tượng, phương thức đó bắt buộc phải là static (thuộc cấp độ Class).

### 2. khi nào dùng @BeforeAll và khi nào dùng @BeforeEach 
* dùng @BeforeAll khi mở kết nối test 1 lần 
* dùng @BeforeEach khi mở kết nối trước mỗi test method

# Week1-day4: JUnit, test biên, assertThrows, TDD

## 1. Vì sao phải test cả hai phía của một mốc (ví dụ 89 và 90)?
* **Bắt lỗi lệch 1 đơn vị (*Off-by-one error*):** Lập trình viên rất dễ gõ nhầm giữa `>` và `>=` (hoặc `<` và `<=`).
* **Xác định chuẩn ranh giới chuyển trạng thái:** Hai giá trị sát nhau ở hai bên mốc ($N$ và $N-1$) là vị trí nhạy cảm nhất. Test `90` để đảm bảo mốc trên nhận đúng, và test `89` để đảm bảo không bị "ăn lấn" sang điều kiện của mốc trên.

## 2. `assertThrows` tốt hơn dùng `try/catch` trong test ở điểm nào?
* **Không bị lọt lỗi:** Nếu code không ném ngoại lệ, `assertThrows` sẽ đánh dấu test **FAIL** ngay lập tức. Trong khi đó, `try/catch` sẽ âm thầm chạy qua và báo **PASS SAI** (nếu lập trình viên quên gọi `fail()`).
* **Ngắn gọn, rõ nghĩa:** Viết gọn gàng trong 1 dòng biểu thức Lambda thay vì phải dựng cả khối `try/catch/fail` rườm rà.
* **Dễ kiểm tra thông tin Exception:** Trả về chính đối tượng Exception để kiểm tra tiếp message hoặc nguyên nhân lỗi (ví dụ: `assertEquals("...", ex.getMessage())`).

## 3. Ba bước của TDD (Chu trình RED – GREEN – REFACTOR)
* **Bước 1 (RED – Đỏ):** Viết test cho tính năng mới trước khi viết code thật. Chạy test và test **phải FAIL** (hoặc lỗi biên dịch vì hàm chưa tồn tại).
* **Bước 2 (GREEN – Xanh):** Viết code nghiệp vụ **tối thiểu vừa đủ** vào class chính để test chuyển sang **PASS**.
* **Bước 3 (REFACTOR – Tối ưu):** Dọn dẹp, tái cấu trúc mã nguồn (xóa code trùng lặp, tối ưu thuật ngữ/tên biến) nhưng đảm bảo toàn bộ bộ test **vẫn tiếp tục xanh**.

# Week1-day5: Tìm lõi bằng test, Git merge và rebase

## 1. tìm lỗi băng test
viết test theo đặc tả để check logic code
## 2. tìm hiểu về merge và rebase
sự khác nhau về mã băm của các nhánh

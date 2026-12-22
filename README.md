# LinkIQ AI — Java Full Stack URL Shortener & Smart QR Studio

🚀 **Live Demo:** https://linkiq-ai-fullstack.onrender.com

💻 **GitHub Repository:** https://github.com/shubham-shinde04/linkiq-ai-fullstack

An industry-grade **Java Full Stack** URL Shortener built with **Spring Boot 3**, **Spring Data JPA**, **H2 / PostgreSQL**, **Google ZXing** (for styled dynamic QR codes), and **AI Safety Shield + Smart Alias Generator**.

## 🌐 Live Project

Try LinkIQ AI directly in your browser:

**https://linkiq-ai-fullstack.onrender.com**

## ✨ Unique Features

- **AI Safety & Phishing Shield**: Calculates a 0–100 safety score, detects suspicious patterns/unencrypted HTTP, and auto-categorizes links.
- **AI Brandable Alias Generator**: Suggests catchy, SEO-friendly short slugs based on the target domain & path.
- **Dynamic QR Code Studio (ZXing)**: Generate and download custom-colored high-resolution PNG QR codes & branded posters.
- **Smart Link Expiry & Click Limits**: Configure expiration dates, max click caps, and UTM campaign parameters.
- **Real-Time Analytics**: Track clicks, QR scans, and traffic breakdown by category.

## 🛠️ Technology Stack

- **Backend:** Java, Spring Boot 3, Spring Data JPA
- **Database:** H2 / PostgreSQL
- **Frontend:** HTML, CSS, JavaScript
- **QR Code:** Google ZXing
- **Build Tool:** Maven
- **Deployment:** Render
- **Version Control:** Git & GitHub

## 💻 Run Locally (Zero Setup with H2)

```bash
mvn spring-boot:run
```

Open: `http://localhost:8080`

H2 Console: `http://localhost:8080/h2-console`

## 🐳 Run with Docker + PostgreSQL

```bash
export GEMINI_API_KEY=your_key_here
docker compose up --build
```

## 🔗 REST API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/urls` | Create short URL with AI safety scan & Base62 fallback |
| `GET` | `/api/urls` | List all links with click & QR analytics |
| `POST` | `/api/ai/analyze` | Analyze URL safety score, category & alias ideas |
| `GET` | `/api/urls/{code}/qr` | Download custom-colored PNG QR code (ZXing) |
| `GET` | `/r/{code}` | Redirect (302) with expiry/max-click check & tracking |
| `GET` | `/api/analytics/summary` | KPI totals (links, clicks, QR scans, safety rate) |
| `DELETE` | `/api/urls/{code}` | Delete a short link |

## 👨‍💻 Developer

**Shubham Shinde**

- GitHub: https://github.com/shubham-shinde04
- LinkedIn: https://linkedin.com/in/shubham-shinde-3484a329b

---

⭐ If you like this project, consider giving it a star on GitHub!

**Built with Java Full Stack Development.**

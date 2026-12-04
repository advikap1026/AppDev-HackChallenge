# housemaid backend
FROM python:3.12-slim

WORKDIR /app
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY src/ ./src/

# The SQLite database lives here; mount a volume on it so data survives restarts
ENV HOUSEMAID_DB=data/housemaid.db
RUN mkdir -p src/data

EXPOSE 8000
# Fill in the demo house the first time, then serve with gunicorn
CMD ["sh", "-c", "[ -f src/data/housemaid.db ] || python src/seed.py; gunicorn --chdir src --bind 0.0.0.0:8000 --workers 2 app:app"]

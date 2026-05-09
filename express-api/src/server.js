import 'dotenv/config';
import { createApp } from './app.js';
import { connectDb } from './config/database.js';

const PORT = process.env.PORT || 3000;
const uri = process.env.MONGODB_URI || 'mongodb://127.0.0.1:27017/urban-wheels';

await connectDb(uri);
const app = createApp();
app.listen(PORT, () => {
  console.log(`API em http://localhost:${PORT}`);
  console.log(`Swagger UI em http://localhost:${PORT}/api-docs`);
});

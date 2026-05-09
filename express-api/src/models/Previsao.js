import mongoose from 'mongoose';

const previsaoSchema = new mongoose.Schema({
  id: { type: Number, required: true, unique: true, index: true },
  dataDia: { type: String, required: true },
  condicao: { type: String, required: true },
  temperatura: { type: Number, required: true },
  localidadeId: { type: Number, required: true, index: true },
});

export const Previsao = mongoose.model('Previsao', previsaoSchema);

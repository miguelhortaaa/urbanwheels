import mongoose from 'mongoose';

const localidadeSchema = new mongoose.Schema({
  id: { type: Number, required: true, unique: true, index: true },
  nome: { type: String, required: true },
  latitude: { type: Number, required: true },
  longitude: { type: Number, required: true },
});

export const Localidade = mongoose.model('Localidade', localidadeSchema);

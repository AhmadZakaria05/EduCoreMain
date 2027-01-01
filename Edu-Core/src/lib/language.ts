import { createContext, useContext } from 'react'
export type Language = 'en' | 'ar'
export const LanguageContext = createContext<{ language: Language; setLanguage: (value: Language) => void }>({ language: 'en', setLanguage: () => undefined })
export const useArabic = () => useContext(LanguageContext).language === 'ar'
export const useLanguage = () => useContext(LanguageContext)

import { useAuth as useAuthentication } from '../context/AuthContext';

const useAuth = () => useAuthentication();

export default useAuth;
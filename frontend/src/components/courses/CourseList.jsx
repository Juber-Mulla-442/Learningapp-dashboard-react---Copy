import React, { useEffect, useReducer } from 'react';
import { getCourses } from '../../api/coursesApi';
import CourseCard from './CourseCard';
import './courses.css';

const initialState = {
    courses: [],
    loading: true,
    error: null,
};

/**
 * The three pieces of state on this screen describe one situation rather than
 * three independent ones: a request is either still running, or it finished
 * with a list of courses, or it finished with an error. A reducer keeps that
 * one situation in a single place, so the two ways the request can end can no
 * longer disagree with each other.
 */
const courseListReducer = (state, action) => {
    switch (action.type) {
        case 'loaded':
            return { courses: action.courses, loading: false, error: null };
        case 'failed':
            return { courses: state.courses, loading: false, error: action.error };
        default:
            return state;
    }
};

export { courseListReducer, initialState as courseListInitialState };

const CourseList = () => {
    const [state, dispatch] = useReducer(courseListReducer, initialState);
    const { courses, loading, error } = state;

    useEffect(() => {
        const loadCourses = async () => {
            try {
                const data = await getCourses();
                dispatch({ type: 'loaded', courses: data });
            } catch (err) {
                dispatch({ type: 'failed', error: err.message });
            }
        };

        loadCourses();
    }, []);

    if (loading) {
        return <div>Loading...</div>;
    }

    if (error) {
        return <div>Error: {error}</div>;
    }

    return (
        <div className="course-list">
            {courses.map((course) => (
                <CourseCard key={course.id} course={course} />
            ))}
        </div>
    );
};

export default CourseList;
